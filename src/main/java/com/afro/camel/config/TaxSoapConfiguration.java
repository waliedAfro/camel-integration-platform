package com.afro.camel.config;

import org.apache.camel.component.cxf.common.DataFormat;
import org.apache.camel.component.cxf.jaxws.CxfEndpoint;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.afro.camel.soap.TaxService;

@Configuration
@Profile("app3")
public class TaxSoapConfiguration {

    @Bean("app3TaxClient")
    public CxfEndpoint app3TaxClient(

        @Value("${demo.service.tax-url}/service-tax")String taxUrl) {
        CxfEndpoint endpoint = new CxfEndpoint();

        endpoint.setAddress(taxUrl);
        endpoint.setServiceClass(TaxService.class);
        endpoint.setDataFormat(DataFormat.POJO);

        System.out.println("SOAP CLIENT ADDRESS: " + taxUrl);
        return endpoint;
    }
}
