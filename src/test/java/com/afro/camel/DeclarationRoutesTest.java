package com.afro.camel;

import java.util.List;

import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class DeclarationRoutesTest {

    @Autowired
    ProducerTemplate producerTemplate;

    @Test
    void directRouteDeclarationProcess() {
        producerTemplate.sendBodyAndHeader(
                "direct:declaration-choice",
                "DEC-101",
                "declarationType",
                "EXPORT");

    }

    @Test
    void directRouteDeclarationProcessWithStatus() {
        producerTemplate.sendBodyAndHeader(
                "direct:declaration-filter",
                "DEC-101",
                "status",
                "APPROVED");
    }

    @Test
    void directRouteDeclarationProcessWithInvalidStatus() {
        producerTemplate.sendBodyAndHeader(
                "direct:declaration-filter",
                "DEC-101",
                "status",
                "PENDING");
    }

    @Test
    void directRouteDeclarationItems() {

        List<String> items = List.of(
                "Laptop",
                "Monitor",
                "Keyboard");

        producerTemplate.sendBody(
                "direct:declaration-items",
                items);
    }

    @Test
    void directRouteDeclarationItemsInspectionReslut() {

        producerTemplate.sendBodyAndHeader(
                "direct:inspection-result",
                "Laptop: PASS",
                "declarationId",
                "DEC-201");

        producerTemplate.sendBodyAndHeader(
                "direct:inspection-result",
                "Monitor: PASS",
                "declarationId",
                "DEC-201");

        producerTemplate.sendBodyAndHeader(
                "direct:inspection-result",
                "Keyboard: PASS",
                "declarationId",
                "DEC-201");
    }

    @Test
    void directRouteDeclarationMulticast() {

        producerTemplate.sendBody(
                "direct:declaration-multicast",
                "DEC-301");
    }

    @Test
    void directRouteDeclarationWireTap() {
        producerTemplate.sendBody(
                "direct:declaration-submit",
                "DEC-401");
    }

}
