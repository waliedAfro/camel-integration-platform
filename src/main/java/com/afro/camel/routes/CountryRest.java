package com.afro.camel.routes;


import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.stereotype.Component;

import com.afro.camel.dto.CountryResponse;

@Component
public class CountryRest extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        configureRest();
        configureCountryRoute() ;
    }

    private void configureRest() {

        restConfiguration()
                .component("platform-http")
                .bindingMode(RestBindingMode.off)
                .inlineRoutes(false);

        rest("/mock/service")

                .get("/country")
                .produces("application/json")
                .to("direct:app3-country") ;
        

    }

    private void configureCountryRoute() {

        from("direct:app3-country")
                .routeId("app3-country")

                .setBody(constant(new CountryResponse("QA", "Qatar")))

                .marshal().json(JsonLibrary.Jackson)

                .setHeader(Exchange.CONTENT_TYPE,constant("application/json"))

                .setHeader(Exchange.HTTP_RESPONSE_CODE,constant(200));
    }

}
