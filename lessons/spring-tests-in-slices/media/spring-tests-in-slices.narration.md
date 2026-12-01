# Narration: Spring tests in slices

One item per scene of [spring-tests-in-slices.scenes](spring-tests-in-slices.scenes). The intro and closing slides have
their own narration, in [spring-tests-in-slices.slides.md](spring-tests-in-slices.slides.md). Written to be spoken.

1. Step one. The version catalogue. Spring Boot's list of versions goes in first, with the starters whose versions it
   sets. A starter is one dependency that brings a whole feature. Then come H2, and WireMock's standalone jar, which
   carries its own web server, so it runs beside Spring Boot 4.
2. Step two. The lesson's build file. The first starters build the service: the web layer, the database code, and the
   client for the courier. Below them are the test starters. The main one brings the JSON slice, JUnit and Mockito.
   One more brings the web slice, and another the data slice. Last come WireMock, for the courier, and H2, the
   in-memory database every test uses.
3. Here is the code under test, today's delivery answer. A change for the printed delivery notes gave the due date a
   day-first pattern. So the service now writes the date day first, where its description says year first. Every
   caller that reads the date year first now breaks.
4. Now, the weak tests. Their base class starts the whole application, on a free port. WireMock is a library that
   stands in for another web service. Here it answers as the courier. It starts once, and a setting hands the
   application its address. Spring then starts every part of the service, the database included.
5. Each weak test asks the running service for Ann's deliveries. One looks for her two references. One checks the
   delivered parcel is left out. One looks for what the courier said. None of them reads the date.
6. Now, the strong tests, one slice at a time. The web slice annotation starts only the controller and Spring's web
   layer. Mockito puts a stub in place of the service, and the test tells it the one answer to give. The test then
   checks the address, the status, and the list of references.
7. The data slice starts only the repository and H2, and rolls back each test's rows. The test saves four deliveries.
   Then it checks the query returns Ann's two still to come, earliest first.
8. And the JSON slice starts only Jackson, the library that writes the JSON, set up as the application sets it up. It
   checks the answer for one delivery, field by field, exactly as the description gives it.
9. We run every test against today's service. Every whole-application test passes. Only the JSON slice fails, and it
   names the field: the due date. It expected year first, and got day first.
10. Now the fixed answer. It writes the date as the description gives it. We run the same tests. [pause 1s] All 9 tests
    pass. The slices check each layer, and one test of the whole application checks the wiring.
