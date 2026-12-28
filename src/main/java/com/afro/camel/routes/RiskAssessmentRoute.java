package com.afro.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.processor.aggregate.GroupedBodyAggregationStrategy;
import org.springframework.stereotype.Component;

import com.afro.camel.dto.Declaration;

@Component
public class RiskAssessmentRoute extends RouteBuilder {

    private static final int EXPECTED_ITEMS = 3;

    @Override
    public void configure() throws Exception {

        configureDeclarationEntry();

        configureDeclarationRiskAssessment();

        configureFilterDeclaration();

        configureSplitterDeclarationItem();

        configureAggregateRiskItemResult();

        configureMulticastDeclaration();

        configureWireTapDeclaration();

    }

    private void configureDeclarationEntry() {

        from("direct:declaration-submitted")

                .routeId("risk-declaration-entry-route")

                .process(exchange -> {

                    Declaration declaration = exchange
                            .getMessage()
                            .getBody(Declaration.class);

                    if (declaration == null) {
                        throw new IllegalArgumentException(
                                "Declaration is required");
                    }

                    if (declaration.declarationId() == null
                            || declaration.declarationId().isBlank()) {

                        throw new IllegalArgumentException(
                                "Declaration ID is required");
                    }

                    exchange.getMessage().setHeader(
                            "declarationId",
                            declaration.declarationId());

                    exchange.getMessage().setHeader(
                            "riskLevel",
                            declaration.riskLevel());

                    exchange.getMessage().setHeader(
                            "status",
                            declaration.status());
                })

                .wireTap("direct:risk-audit")

                .to("direct:risk-assessment");
    }

    private void configureDeclarationRiskAssessment() {

        from("direct:risk-assessment")

                .routeId("risk-assessment-route")

                .choice()

                .when(header("riskLevel").isEqualTo("HIGH"))
                .to("direct:risk-high")

                .when(header("riskLevel").isEqualTo("MEDIUM"))
                .to("direct:risk-medium")

                .when(header("riskLevel").isEqualTo("LOW"))
                .to("direct:risk-low")

                .otherwise()
                .to("direct:risk-invalid")

                .end();

        from("direct:risk-high")
                .routeId("risk-high-route")
                .log("HIGH RISK: ${header.declarationId}")
                .to("direct:risk-filter");

        from("direct:risk-medium")
                .routeId("risk-medium-route")
                .log("MEDIUM RISK: ${header.declarationId}")
                .to("direct:risk-filter");

        from("direct:risk-low")
                .routeId("risk-low-route")
                .log("LOW RISK: ${header.declarationId}")
                .to("direct:risk-filter");

        from("direct:risk-invalid")
                .routeId("risk-invalid-route")
                .log("INVALID RISK: ${header.declarationId}");
    }

    private void configureFilterDeclaration() {
        from("direct:risk-filter")

                .routeId("risk-filter-route")

                .filter(header("status").isEqualTo("APPROVED"))

                .log("APPROVED: ${header.declarationId}")

                .to("direct:risk-items-split")

                .end();

    }

    private void configureSplitterDeclarationItem() {

        from("direct:risk-items-split")

                .routeId("risk-item-split-route")

                .bean("messageService", "getDeclarationItem")

                .split(body())

                .stopOnException()

                .to("direct:risk-item-assess")

                .end()

                .log("Item submission finished: "
                        + "${header.declarationId}");

        from("direct:risk-item-assess")

                .routeId("risk-item-assess-route")

                .log("Assessing item: "
                        + "${exchangeProperty.CamelSplitIndex}"
                        + " - ${body}")

                .transform(simple("${body}: INSPECTED"))

                .to("direct:risk-item-result");

    }

    private void configureAggregateRiskItemResult() {

        from("direct:risk-item-result")

                .routeId("risk-item-aggregation-route")

                .aggregate(
                        header("declarationId"),
                        new GroupedBodyAggregationStrategy())

                .completionSize(EXPECTED_ITEMS)

                .completionTimeout(10000)

                .to("direct:risk-aggregation-result")

                .end();

        from("direct:risk-aggregation-result")

                .routeId("risk-aggregation-result-route")

                .log("Declaration: ${header.declarationId}")

                .log("Aggregation Size: "
                        + "${exchangeProperty.CamelAggregatedSize}")

                .log("Completed By: "
                        + "${exchangeProperty.CamelAggregatedCompletedBy}")

                .log("Results: ${body}")

                .choice()

                .when(exchangeProperty("CamelAggregatedSize")
                        .isEqualTo(EXPECTED_ITEMS))

                .to("direct:risk-completed-inspection")

                .otherwise()

                .to("direct:risk-incomplete-inspection")

                .end();

        from("direct:risk-incomplete-inspection")

                .routeId("risk-incomplete-inspection-route")

                .log("INCOMPLETE INSPECTION: "
                        + "${header.declarationId}, "
                        + "received=${exchangeProperty.CamelAggregatedSize}");
    }

    private void configureMulticastDeclaration() {
        from("direct:risk-completed-inspection")

                .routeId("risk-completed-inspection-route")

                .multicast()

                .to(
                        "direct:risk-tax-calculation",
                        "direct:risk-notification")

                .end()

                .log("Multicast completed: ${header.declarationId}");

        from("direct:risk-tax-calculation")

                .routeId("risk-tax-calculation-route")

                .log("TAX: ${header.declarationId}, Items: ${body}");

        from("direct:risk-notification")

                .routeId("risk-notification-route")

                .log("NOTIFICATION: ${header.declarationId}");
    }

    private void configureWireTapDeclaration() {
        from("direct:risk-audit")

                .routeId("risk-audit-route")

                .delay(500)

                .log("AUDIT: Declaration received "
                        + "${header.declarationId}");
    }
}
