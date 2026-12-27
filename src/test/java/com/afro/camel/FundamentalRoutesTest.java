package com.afro.camel;

import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "camel.main.run-controller=false",
        "demo.timer.period=60000",
        "demo.timer.repeat-count=1"
})
class FundamentalRoutesTest {

    @DynamicPropertySource
    static void directories(DynamicPropertyRegistry registry) throws IOException {
        Path root = Files.createTempDirectory("camel-task1-test-");
        registry.add("demo.input-dir", () -> root.resolve("input").toString());
        registry.add("demo.output-dir", () -> root.resolve("output").toString());
    }

    @Autowired
    ProducerTemplate producerTemplate;

    @Test
    void directRouteShouldProcessAndFormatMessage() {
        String result = producerTemplate.requestBodyAndHeader(
                "direct:process-message", "  hello camel  ", "source", "TEST", String.class);
        assertEquals("[PROCESSED] HELLO CAMEL", result);
    }
}
