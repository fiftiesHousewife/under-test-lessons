# Slides: Spring tests in slices

Sources: Spring Boot's reference documentation, testing section (test slices: @WebMvcTest, @DataJpaTest, @JsonTest;
@MockitoBean; MockMvcTester; JacksonTester; the test context kept between test classes that ask for the same one);
h2database.com (H2, a SQL database written in Java, with an in-memory mode); site.mockito.org (Mockito, a library for
stand-ins in Java tests); github.com/FasterXML/jackson (Jackson, the JSON library Spring Boot uses); Maven Central
(org.springframework.boot:spring-boot, 1.0.0 published in April 2014 and 4.0.0 in November 2025;
spring-boot-test-autoconfigure, which holds the slices, first published with 1.4.0 in July 2016); WireMock's
download page (the standalone jar carries its own Jetty); this lesson's build, where plain WireMock 3 can't start
beside Spring Boot 4.

## intro: Spring tests in slices
- A change to how one date is written
- Every caller that reads the date breaks
- Every test passes
Picture: road
Say: This lesson covers Spring tests in slices: testing one layer of a Spring Boot service at a time, with only the
  part of Spring that layer needs. [pause 600ms] Here is what they catch. A small change alters how a service writes
  one date. Every caller that reads the date breaks. And every test still passes.

## intro: Our example: a shop's delivery service
- It lists a customer's deliveries still to come, as JSON
- Each with its due date, and what the courier's tracking service says
- Its description gives the due date year first: 2026-11-23
Picture: basket
Say: Our example is a shop's delivery service. It lists a customer's deliveries still to come, as JSON. Each one has its
  due date, and what the courier's tracking service says about it. The service's description gives the due date as an
  ISO date, the international standard, year first.

## intro: Why every test passed
- A change for the printed notes wrote the date day first
- Every test starts the whole application
- Each looks for words in the answer, never the date
Picture: magnifier
Say: So why did every test pass? [pause 1s] A change for the printed delivery notes made the service write the due date
  day first. Callers that read it year first now break. But every test starts the whole application, which is slow. So
  the tests are few, and they check loosely. Each one looks for a word in the answer, and none of them reads the date.

## intro: Spring Boot
- A framework that builds a Java service from its parts
- It joins the web layer, the database and the clients
- It starts the whole service from its settings
Picture: server
Say: Spring Boot is a framework for building Java services. It joins the parts of a service together: the web layer
  that takes requests, the code that reads the database, and the clients that call other services. Then it starts the
  whole service, from its settings. Its test library can start all of it, or just one layer.

## intro: What the whole-application tests cover
- Every part of the service starts
- H2 stands in for the database, WireMock for the courier
- The date is inside the frame, but no test reads it
Diagram: The whole application
Say: Today's tests start the whole application. Every part of the service starts, so every part is inside the frame. An
  in-memory database stands in for the real one, and WireMock answers as the courier. The bug is inside the frame too.
  But the tests only look for words in the answer, so none of them notices the date.

## intro: The web slice
- Only the controller and Spring's web layer start
- A Mockito stub gives the service's answer
- It checks the address, the status and the list
Diagram: The web slice
Say: Spring calls one layer, started on its own, a slice. The first is the web slice. It starts only the controller,
  and Spring's web layer. Mockito, a library for stand-ins, gives a stub in place of the service. A stub gives a fixed
  answer. So the test checks the address, the status and the list, with no database and no courier.

## intro: The data slice
- Only the repository and an in-memory database start
- H2: a database written in Java, empty for each test
- It checks the query: the right rows, in the right order
Diagram: The data slice
Say: Next, the data slice. It starts only the repository, the code that runs the query, and a database. The database is
  H2, written in Java, and it runs in memory, inside the test. It starts in a moment, and each test gets it empty. So
  the test checks the query returns the right rows, in the right order.

## intro: The JSON slice
- Only Jackson starts, the library that writes the JSON
- It is set up as the application sets it up
- It checks one answer, field by field
Diagram: The JSON slice
Say: Last, the JSON slice. It starts only Jackson, the library that writes the service's JSON, set up as the
  application sets it up. Nothing else runs. The test asks for the JSON of one answer, and checks every field. Now the
  date is inside a frame that checks it.

## intro: Why slices
- Each slice starts in a fraction of the time
- So a test can afford to check its layer exactly
- One whole-application test stays, for the wiring
Picture: scales
Say: Why slices? [pause 1s] A whole-application test could read the date too. But each one starts everything, so teams
  keep them few, and loose. A slice starts in a fraction of the time, so there's room for a test that checks its layer
  exactly. And one whole-application test stays, to check the layers are joined up.

Include: how-we-build

## closing: When to use slices
- A slice for each layer's details: addresses and statuses, queries, the JSON callers read
- One whole-application test, or a few, for the wiring
- On Spring Boot 4, WireMock's standalone jar, or Spring's MockRestServiceServer
Picture: map
Say: When should you use slices? [pause 1600ms] Use a slice for each layer's details: addresses and statuses, the
  queries, and the JSON that callers read. Keep one test of the whole application, or a few, for the wiring. And on
  Spring Boot 4, use WireMock's standalone jar, which carries its own web server, or Spring's own stand-in for a service
  the code calls.

## closing: Where slices came from
- Spring Boot was first released in 2014
- Its test slices arrived with Spring Boot 1.4, in 2016
- Spring Boot 4 came out in November 2025
Picture: book
Say: Spring Boot was first released in 2014. Its test slices arrived with Spring Boot 1.4, in 2016, and Spring Boot 4
  came out in November 2025.

## closing: Find out more
- https://docs.spring.io/spring-boot/reference/testing/index.html — Spring Boot's guide to testing, and its slices
- {lessons-repo}/tree/main/lessons/spring-tests-in-slices — run this lesson yourself: its test code and examples
- Exercise: test the courier's client on its own; the README has the steps and the answer
Picture: globe
Say: To find out more, start with Spring Boot's guide to testing. The links on screen also take you to this lesson's
  test code and examples, to run yourself. And try the exercise in the README: test the courier's client on its own,
  with Spring's stand-in server, and check what it says when the courier answers with nothing.
