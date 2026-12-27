package com.afro.camel.routes;

import com.afro.camel.processors.MessageProcessor;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class FundamentalRoutes extends RouteBuilder {

    private final MessageProcessor messageProcessor;

    public FundamentalRoutes(MessageProcessor messageProcessor) {
        this.messageProcessor = messageProcessor;
    }

    @Override
    public void configure() {

        // Shared synchronous route: called by Timer, File or ProducerTemplate.
        from("direct:process-message")
            .routeId("message-processing-route")
            .process(messageProcessor)
            .to("bean:messageService?method=format")
            .log("Processed [${header.source}]: ${body}");

        // Generate three messages, one every five seconds.
        from("timer:task1?period={{demo.timer.period}}"
                + "&repeatCount={{demo.timer.repeat-count}}")
            .routeId("timer-route")
            .setHeader("source", constant("TIMER"))
            .setBody(constant("hello apache camel"))
            .to("direct:process-message")
            .log("Timer result: ${body}");

        // Process .txt files and archive the originals after successful processing.
        from("file:{{demo.input-dir}}?includeExt=txt&move=.processed"
                + "&readLock=changed&charset=UTF-8")
            .routeId("file-integration-route")
            .setHeader("source", constant("FILE"))
            .log("Reading: ${header.CamelFileNameOnly}")
            .to("direct:process-message")
            .to("file:{{demo.output-dir}}?fileName=${header.CamelFileNameOnly}"
                    + "&charset=UTF-8")
            .log("Wrote: ${header.CamelFileNameOnly}");
    }
}
