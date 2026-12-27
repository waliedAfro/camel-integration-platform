# Apache Camel Fundamentals 

Java 21, Spring Boot 4.1.3, Apache Camel 4.22.3 LTS, Maven.

## Run

1. Open the project in IntelliJ IDEA as a Maven project (select pom.xml).
2. Use JDK 21 and Maven 3.9+.
3. From the project root, run `mvn clean test`, then `mvn spring-boot:run`.
4. Observe three scheduled Timer messages.
5. The included data/input/hello.txt is consumed, transformed into data/output/hello.txt, and archived in data/input/.processed/hello.txt.
6. Stop the running application with Ctrl+C.

The output file contains `[PROCESSED] HELLO ENTERPRISE INTEGRATION`.
Relative paths resolve against your working directory. Copy a new .txt file into data/input to repeat the demo. Existing output files with the same name can be overwritten by the File producer's default behavior; use fresh filenames for experiments.

## Routes

- timer-route: Timer -> set header/body -> Direct
- file-integration-route: File -> set header -> Direct -> File
- message-processing-route: Direct -> Processor -> Spring Bean

Timer generates three messages at five-second intervals after its initial delay. The application stays running to poll the input directory. The shared Direct route runs synchronously in the same CamelContext and returns the processed body to the caller.

The processor normalizes text and sets a processed header. The service prefixes the text with [PROCESSED]. The provided integration test exercises the shared Direct route via ProducerTemplate.

The project is educational: the input/output are local folders; production idempotency, collision handling and robust error handling are later lessons.

## Exercise

Add a route from timer:customs?period=3000&repeatCount=3 with body "customs declaration submitted" and header source=CUSTOMS. Call the shared Direct route and log the result. Then add a new file to the input directory and verify the output and archive. Explain why Direct is not an asynchronous message queue.

Official documentation: https://camel.apache.org/camel-spring-boot/4.22.x/
