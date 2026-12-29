package com.afro.camel.routes;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.processor.aggregate.GroupedBodyAggregationStrategy;
import org.springframework.stereotype.Component;

@Component
public class DeclarationRoutes extends RouteBuilder {

    private final String DECLARATION_TYPE = "declarationType";

    @Override
    public void configure() throws Exception {

       
        configureChoice();

        // FILTER
        configureFilter();

        // integrate declaration item
        configureSplitter();

        // integrate declaration inspection reslut
        configureAggregator();

        // integrate declaration multicast
        configureMulticast();

        // integrate wire Tap
        configureWireTap();

    }

    private void configureChoice() {
        from("direct:declaration-choice")
                .routeId("declaration-route")
                .choice()
                .when(header(DECLARATION_TYPE)
                        .isEqualTo("IMPORT"))
                .to("direct:import-declaration")

                .when(header(DECLARATION_TYPE)
                        .isEqualTo("EXPORT"))
                .to("direct:export-declaration")

                .when(header(DECLARATION_TYPE)
                        .isEqualTo("TRANSIT"))
                .to("direct:transit-declaration")

                .otherwise()
                .to("direct:unsupport-declaration")
                .end();

        // integrate import declaration
        from("direct:import-declaration")
                .routeId("import-route")
                .log("IMPORT : ${body}");

        // integerate export declaration
        from("direct:export-declaration")
                .routeId("export-route")
                .log("EXPORT : ${body}");

        // integerate transit
        from("direct:transit-declaration")
                .routeId("transit-route")
                .log("TRANSIT : ${body}");

        // Handel Unsupport Declaration
        from("direct:unsupport-declaration")
                .routeId("unsupport-declaration")
                .log("UNSUPPORT : ${body}");
    }

    private void configureFilter() {
        from("direct:declaration-filter")
                .routeId("filter-route")
                .log("Recieved : ${body}")

                .filter(header("status")
                        .isEqualTo("APPROVED"))

                .to("direct:declaration-approved")
                .end();

        from("direct:declaration-approved")
                .routeId("dec-app-route")
                .log("APPROVED : ${body}");
    }

    private void configureSplitter() {
        from("direct:declaration-items")
                .routeId("declaration-item-route")
                .split(body())
                // .parallelProcessing()
                .stopOnException()
                .to("direct:inspect-item")
                .end()
                .log("finished inspecting items : ${body}");

        // integrate declaration inspection
        from("direct:inspect-item")
                .routeId("inspect-item-route")
                .log("Inspecting item :"
                        + "${exchangeProperty.CamelSplitIndex} :"
                        + "${body}");
    }

    private void configureAggregator() {
        from("direct:inspection-result")
                .routeId("inspect-result-route")

                .aggregate(
                        header("declarationId"),
                        new GroupedBodyAggregationStrategy())
                .completionSize(3)
                .completionTimeout(10000)

                .to("direct:items-aggregate-result")
                .end();

        from("direct:items-aggregate-result")
                .routeId("item-aggregat-result-route")

                .log("Declaration :"
                        + "${exchangeProperty.CamelAggregatedCorrelationKey}")

                .log("Aggregate Size : "
                        + "${exchangeProperty.CamelAggregatedSize}")

                .log("Completed by :"
                        + "${exchangeProperty.CamelAggregatedCompletedBy}")

                .log("Result : ${body}");

    }

    private void configureMulticast() // Declaration Multicat to Tax , Risk Assessement and Notification
    {
        from("direct:declaration-multicast")
                .routeId("dec-multicast-route")

                .multicast()
                // .parallelProcessing()
                .to("direct:declaration-tax",
                        "direct:declaration-risk",
                        "direct:declaration-notification")
                .end()

                .log("Multicast Completed : ${body}");

        from("direct:declaration-tax")
                .routeId("dec-tax-route")
                .log("Tax : ${body}");

        from("direct:declaration-risk")
                .routeId("dec-risk-route")
                .log("RISK : ${body}");

        from("direct:declaration-notification")
                .routeId("dec-notif-route")
                .log("NOTIFICATION : ${body}");

    }

    private void configureWireTap() { // declaration wire tap

        from("direct:declaration-submit")
                .routeId("dec-submit-route")
                .wireTap("direct:declaration-audit")
                .log("MAIN : ${body}");

        from("direct:declaration-audit")
                .routeId("dec-audit-route")
                .delay(750)
                .log("AUDIT : received copy of : ${body}");

    }

    
}
