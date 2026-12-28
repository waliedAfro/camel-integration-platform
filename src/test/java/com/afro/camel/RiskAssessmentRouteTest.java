package com.afro.camel;

import java.util.List;

import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.afro.camel.dto.Declaration;

@SpringBootTest
public class RiskAssessmentRouteTest {

    @Autowired
    ProducerTemplate producerTemplate;

    @Test
    void directRouteDeclarationRiskAssessment() {
        Declaration declaration = new Declaration(
                "DEC-5001",
                "HIGH",
                "APPROVED",
                List.of(
                        "Laptop",
                        "Monitor",
                        "Keyboard"));

        producerTemplate.sendBody(
                "direct:declaration-submitted",
                declaration);
    }

    @Test
    void directRouteDeclarationRiskAssessmentInCompleteAggregate() {
        Declaration incompleteDeclaration = new Declaration(
                "DEC-5002",
                "MEDIUM",
                "APPROVED",
                List.of(
                        "Laptop",
                        "Monitor"));

        producerTemplate.sendBody(
                "direct:declaration-submitted",
                incompleteDeclaration);
    }
}
