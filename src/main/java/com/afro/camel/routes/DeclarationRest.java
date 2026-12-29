package com.afro.camel.routes;

import java.util.List;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.afro.camel.dto.CountryResponse;
import com.afro.camel.dto.Declaration;

@Component
@Profile("app3")
public class DeclarationRest extends RouteBuilder {

    @Override
    public void configure() throws Exception {

        configureRest();

        configureHealthRoute();

        configureCountryRoute();

        configureTransformation();

        configureSubmissionRoute();

        configureSoapServer();

        configureSOAPclient();

    }

    private void configureRest() {

        restConfiguration()
                .component("platform-http")
                .bindingMode(RestBindingMode.off)
                .inlineRoutes(false);

        rest("/api/v1/app3")

                .get("/health")
                .produces("application/json")
                .to("direct:app3-health")

                .get("/country")
                .produces("application/json")
                .to("direct:app3-country-client")

                .post("/declaration")
                .consumes("application/json")
                .produces("application/json")
                .to("direct:app3-submit")

                .post("/convert/xml")
                .consumes("application/json")
                .produces("application/xml")
                .to("direct:app3-json-to-xml")

                .post("/convert/json")
                .consumes("application/xml")
                .produces("application/json")
                .to("direct:app3-xml-to-json")

                .get("/tax/{declarationId}")
                .produces("application/json")
                .to("direct:app3-tax-soap-client");
    }

    private void configureHealthRoute() {

        from("direct:app3-health")
                .routeId("app3-health")

                .setBody(constant(Map.of("status", "UP")))

                .marshal().json(JsonLibrary.Jackson)

                .setHeader(
                        Exchange.CONTENT_TYPE,
                        constant("application/json"))

                .setHeader(
                        Exchange.HTTP_RESPONSE_CODE,
                        constant(200));
    }

    private void configureSubmissionRoute() {

        from("direct:app3-submit")
                .routeId("app3-submit")

                .unmarshal()
                .json(JsonLibrary.Jackson, Declaration.class)

                .process(exchange -> {

                    Declaration declaration = exchange
                            .getMessage()
                            .getBody(Declaration.class);

                    boolean valid = declaration != null
                            && declaration.declarationId() != null
                            && !declaration.declarationId().isBlank()
                            && declaration.items() != null
                            && !declaration.items().isEmpty();

                    exchange.setProperty(
                            "validDeclaration", valid);

                    if (valid) {
                        exchange.setProperty(
                                "app3DeclarationId",
                                declaration.declarationId());
                    }
                })

                .removeHeaders("*")

                .choice()

                .when(exchangeProperty("validDeclaration")
                        .isEqualTo(true))

                .to("direct:declaration-submitted")

                .removeHeaders("*")

                .process(exchange -> {

                    String declarationId = exchange.getProperty(
                            "app3DeclarationId",
                            String.class);

                    exchange.getMessage().setBody(
                            Map.of(
                                    "declarationId", declarationId,
                                    "status", "SUBMITTED"));
                })

                .setHeader(
                        Exchange.HTTP_RESPONSE_CODE,
                        constant(202))

                .otherwise()

                .setBody(constant(Map.of(
                        "status", "REJECTED",
                        "message", "Invalid declaration")))

                .setHeader(
                        Exchange.HTTP_RESPONSE_CODE,
                        constant(400))

                .end()

                .marshal().json(JsonLibrary.Jackson)

                .setHeader(
                        Exchange.CONTENT_TYPE,
                        constant("application/json"));
    }

    private void configureCountryRoute() {

        from("direct:app3-country-client")
                .routeId("app3-country-client")

                .removeHeaders("*")

                .setBody(constant(""))

                .to("{{demo.service.country-url}}"
                        + "?bridgeEndpoint=true"
                        + "&httpMethod=GET")

                .unmarshal().json(JsonLibrary.Jackson, CountryResponse.class)

                .removeHeaders("*")

                .marshal().json(JsonLibrary.Jackson)

                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"));
    }

    private void configureTransformation() {

        from("direct:app3-json-to-xml")

                .routeId("app3-json-to-xml")

                .unmarshal()
                .json(JsonLibrary.Jackson, CountryResponse.class)

                .marshal().jacksonXml()

                .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"));

        from("direct:app3-xml-to-json")

                .routeId("app3-xml-to-json")

                .unmarshal()
                .jacksonXml(CountryResponse.class)

                .marshal().json(JsonLibrary.Jackson)

                .setHeader(Exchange.CONTENT_TYPE,
                        constant("application/json"));
    }

    private void configureSoapServer() {
        from("cxf:app3TaxServer"
                + "?address=/service-tax"
                + "&serviceClass=com.afro.camel.soap.TaxService"
                + "&dataFormat=POJO")

                .routeId("app3-tax-soap-server")

                .log("SOAP Operation: ${header.CamelCxfOperationName}")

                .process(exchange -> {

                    List<?> parameters = exchange
                            .getMessage()
                            .getBody(List.class);

                    if (parameters == null
                            || parameters.isEmpty()
                            || !(parameters.get(0) instanceof String declarationId)
                            || declarationId.isBlank()) {

                        throw new IllegalArgumentException(
                                "Declaration ID is required");
                    }

                    exchange.getMessage().setBody(
                            "DEMO_STATUS_FOR_" + declarationId);
                })

                .log("SOAP Response: ${body}");
    }

    private void configureSOAPclient() {

        from("direct:app3-tax-soap-client")
                .routeId("app3-tax-soap-client")

                .setBody(header("declarationId"))

                .removeHeaders("*")

                .setHeader(
                        "CamelCxfOperationName",
                        constant("getTaxStatus"))

                .setHeader(
                        "CamelCxfOperationNamespace",
                        constant("urn:afro:customs:tax"))

                .process(exchange -> {

                    String declarationId = exchange
                            .getMessage()
                            .getBody(String.class);

                    exchange.getMessage().setBody(
                            List.of(declarationId));
                })

                /*
                 * .to("cxf:app3TaxClient"
                 * + "?address={{demo.service.tax-url}}"
                 * + "&serviceClass=com.afro.camel.soap.TaxService"
                 * + "&dataFormat=POJO")
                 */

                .to("cxf:bean:app3TaxClient")

                .process(exchange -> {

                    List<?> response = exchange
                            .getMessage()
                            .getBody(List.class);

                    exchange.getMessage().setBody(
                            response.get(0));
                })

                // Remove all CXF response headers
                .removeHeaders("*")

                // Convert Java object into JSON
                .marshal().json(JsonLibrary.Jackson)

                // Establish the REST response contract
                .setHeader(
                        Exchange.CONTENT_TYPE,
                        constant("application/json"))

                .setHeader(
                        Exchange.HTTP_RESPONSE_CODE,
                        constant(200))

                .log("REST Response: ${body}");
    }
}
