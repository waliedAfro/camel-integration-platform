package com.afro.camel.processors;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class MessageProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        String body = exchange.getMessage().getBody(String.class);

        if (body == null) {
            throw new IllegalArgumentException("Message body is required");
        }

        exchange.getMessage().setBody(body.trim().toUpperCase(Locale.ROOT));
        exchange.getMessage().setHeader("processed", true);
    }
}
