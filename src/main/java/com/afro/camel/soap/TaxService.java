package com.afro.camel.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(
    name = "TaxPort",
    serviceName = "TaxService",
    targetNamespace = "urn:afro:customs:tax"
)
public interface TaxService {

    @WebMethod(operationName = "getTaxStatus")
    String getTaxStatus( @WebParam(name = "declarationId")String declarationId);
}
