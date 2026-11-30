# Slides: black-box tests of a whole application

Sources: wiremock.org and github.com/wiremock/wiremock (Apache 2.0 licence; created by Tom Akehurst; earliest versions
on Maven Central published in 2012, its GitHub repository begun on 9 October 2011; the request journal and verify, from
its documentation on verifying); rest-assured.io and github.com/rest-assured/rest-assured (Apache 2.0 licence; created
by Johan Haleby); h2database.com (a Java SQL database; embedded and server modes, disk-based or in-memory databases;
an embedded database runs in the application's own process); Michael Feathers, Working Effectively with Legacy Code
(2004), which named characterisation tests; RFC 9110, HTTP Semantics (201 Created, 409 Conflict, Location); the JDBC
documentation for Connection.setAutoCommit and commit (with automatic commits off, changes are kept only when commit is
called).

## intro: Confirmed, then lost
- The customer gets 201 Created
- The order is never saved
- Every unit test passes
Picture: door
Say: In this lesson, we look at black-box tests, with three open-source libraries: WireMock, REST Assured and H2.
  [pause 600ms] Here is what they catch. A customer places an order, and gets 201 [pause 400ms] Created. Yet the order
  is never saved. And every unit test passes.

## intro: Our example: a shop's order service
- A customer orders a quantity of one product
- The service asks the warehouse to put the stock aside
- It keeps the order in its database, as 2 rows: the order and its line
- It answers 201 Created, or 409 Conflict when stock is short
Picture: basket
Say: Our example is a shop's order service. A customer orders a quantity of one product. The service asks the
  warehouse's web service to put that stock aside. Then it keeps the order in its own database, as 2 rows: the order,
  and its line. It answers 201 [pause 400ms] Created, with the order's id. Or, when the warehouse is short of stock, 409
  Conflict.

## intro: Why the order is lost
- Today's code writes both rows in one transaction
- It never commits the transaction
- The database throws both rows away
- The unit tests never run that code
Picture: magnifier
Say: So why is the order lost? [pause 1s] Today's code writes the order and its line in one transaction, so both are
  kept or neither is. But it never commits the transaction. Committing is the step that makes a change permanent. So
  when the connection closes, the database throws both rows away. And the unit tests never run that code.

## intro: What a black-box test is
- It knows only the inputs and the outputs
- It starts the application as it ships
- It talks to it only through its edges
Picture: statement
Say: That's where black-box tests come in. A black-box test knows only what goes in and what comes out, never the code
  inside. It starts the application as it ships, from its own entry point. And it talks to it only through its edges:
  the web requests it receives, the calls it makes, and the rows it writes.

## intro: What the unit test covers
- It builds the order-taking class itself
- A list stands in for the code that saves orders
- A lambda stands in for the warehouse
Diagram: The unit test
Say: Compare the unit test. It builds one class itself, the class with the order rules. A list stands in for the code
  that saves orders, and keeps every order it gets. So the missing commit is outside the unit test's frame. It can't
  fail.

## intro: What the black-box test covers
- The whole service, started as it ships
- WireMock stands in for the warehouse
- H2 is the service's own database
Diagram: The black-box test
Say: The black-box test frames the whole running service. Only the edges have stand-ins. WireMock answers for the
  warehouse, and H2 is the service's own database. Now the code that saves orders is inside the frame, missing commit
  and all. So the black-box test reads what the database really kept.

## intro: WireMock
- A stand-in web server
- It answers as the warehouse would
- It records every call it gets
Picture: server
Say: WireMock is a library that stands in for another web service. The test tells it how to answer, as the warehouse
  would. And it records every request it receives, so the test can check the call the service made.

## intro: H2
- A small database written in Java
- It runs inside the test, with nothing to install
- Each test gets its own, in a temporary folder
Picture: table
Say: H2 is a small database, written in Java. It runs inside the test's own process, so there's no database server to
  install. Each test gets a fresh one, kept in a temporary folder. A real database in a container works the same way.

## intro: REST Assured
- It sends real web requests
- It checks the answers
- It reads like a sentence: given, when, then
Picture: braces
Say: REST Assured is a library for testing web services. It sends real requests to the running service, and checks
  the answers: the status, the headers and the body. A test reads like a sentence. Given [pause 300ms] this order, when
  [pause 300ms] we post it, then [pause 300ms] the answer is 201.

## intro: When to use them
- First, on an untested application
- Before anything inside it changes
- Keep a few: the detailed rules stay in unit tests
- Run them on every pull request, with stand-ins only
Picture: map
Say: When should you use black-box tests? [pause 1600ms] First, on an untested application, before anything inside it
  changes. They record what it does today, so you can change the code underneath. Keep a few. They are slower than unit
  tests, so test the detailed rules in unit tests. And run them on every pull request, with stand-ins only, so they
  never reach anything real.

## intro: What we'll do in the code
- Add the libraries to the build
- Look at the service, its bug and its unit tests
- Set up WireMock, H2 and the settings file
- Send an order, check what comes out, run it on both versions
Picture: terminal
Say: Here's the plan for the code. We add the libraries to the build. We look at the service, its bug, and its unit
  tests. Then we set up WireMock, H2 and a settings file. Finally, we send an order, check everything that comes out,
  and run the test on today's code and on the fix.

Include: how-we-build

## closing: Where it came from
- Black-box tests know only inputs and outputs, never the code inside
- Michael Feathers named characterisation tests in Working Effectively with Legacy Code, in 2004
- It joins outside-in tests, batch file-in file-out and characterisation tests
Picture: book
Say: Black-box tests are an old idea from testing: check what goes in and what comes out, never the code inside.
  Michael Feathers named the tests that record what old code does today characterisation tests, in his 2004 book,
  Working Effectively with Legacy Code. There are 3 other lessons that go with this one: outside-in tests, batch file-in
  file-out, and characterisation tests.

## closing: Find out more
- https://wiremock.org/docs/verifying/ — WireMock's guide to checking the calls it received
- https://rest-assured.io — REST Assured, with its user guide
- https://h2database.com — the H2 database
- {lessons-repo}/tree/main/lessons/black-box-tests — run this lesson yourself: its test code and examples
- Exercise: place two orders in a row, and check both are kept; the README has the steps and the answer
Picture: globe
Say: To find out more, start with WireMock's guide to checking the calls it received, and the REST Assured user guide.
  The links on screen also take you to the H2 database, and to this lesson's test code and examples, to run yourself.
  And try the exercise in the README: place two orders in a row, and check that both are kept.
