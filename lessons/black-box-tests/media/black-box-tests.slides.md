# Slides: black-box tests of a whole application

Sources: wiremock.org and github.com/wiremock/wiremock (Apache 2.0 licence; created by Tom Akehurst; earliest versions
on Maven Central published in 2012, its GitHub repository begun on 9 October 2011; the request journal and verify, from
its documentation on verifying); rest-assured.io and github.com/rest-assured/rest-assured (Apache 2.0 licence; created
by Johan Haleby); github.com/zonkyio/embedded-postgres (Apache 2.0 licence; starts a real PostgreSQL server from
binaries shipped in jars on Maven Central, for macOS, Linux and Windows, with no Docker; its binaries BOM sets the
PostgreSQL version, here 19); postgresql.org documentation (a transaction still
open when its session ends is rolled back); Michael Feathers, Working Effectively with Legacy Code (2004), which named
characterisation tests; RFC 9110, HTTP Semantics (201 Created, 409 Conflict, Location); the JDBC documentation for
Connection.setAutoCommit and commit (with automatic commits off, changes are kept only when commit is called).

## intro: Black-box tests
- The customer gets 201 Created
- The order is never saved
- Every unit test passes
Picture: door
Say: In this lesson, we look at black-box tests, with three open-source libraries: WireMock, REST Assured and
  embedded PostgreSQL. [pause 600ms] Here is what they catch. A customer places an order, and the service responds with
  201, which means successfully created. Yet the order is never saved. And every unit test passes.

## intro: Our example: a shop's order service
- A customer orders a quantity of one product
- The service asks the warehouse to put the stock aside
- It keeps the order in its database, as 2 rows: the order and its line
- It answers 201 Created, or 409 Conflict when stock is short
Picture: basket
Say: Our example is a shop's order service. A customer orders a quantity of one product. The service asks the
  warehouse's web service to put that stock aside. Then it keeps the order in its own database, as 2 rows: the order,
  and its line. It answers with a 201 and the order's id. Or, when the warehouse is short of stock, it answers 409,
  which means a conflict: there isn't enough stock.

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
- A fake, a list, keeps every order
- A stub, a lambda, always says there's stock
Diagram: The unit test
Say: Compare the unit test. It builds one class itself, the class with the order rules. A fake stands in for the code
  that saves orders. It's a list, and it keeps every order it gets. A stub stands in for the warehouse. It's a lambda,
  and it always says there's stock. So the missing commit is outside the unit test's frame. It can't fail.

## intro: What the black-box test covers
- The whole service, started as it ships
- Its own database: real PostgreSQL
- Only the warehouse is a stand-in: WireMock
Diagram: The black-box test
Say: The black-box test frames the whole running service, and its database too. The database is real PostgreSQL, the
  database the shop runs. Only the warehouse has a stand-in: WireMock answers for it. Now the code that saves orders is
  inside the frame, missing commit and all. So the black-box test reads what the database really kept.

## intro: How big is the box?
- The box is the application: all of it runs real
- Its own database is part of the box
- Another team's service is outside it, so it gets a stand-in
- An end-to-end test makes that real too, at a cost
Picture: boundary
Say: So how big is the box? [pause 1s] Black box describes how the test looks at the code: it knows only the inputs
  and the outputs. The box is the application, and all of it runs real, its own database included. The warehouse
  belongs to another team. A test can't start it, or tell it what to answer, so it gets a stand-in. [pause 600ms] An
  end-to-end test makes the warehouse real too. That costs more. It's slower, harder to set up, and it fails for
  reasons outside your code.

## intro: WireMock
- A stand-in web server
- It answers as the warehouse would
- It records every call it gets
Picture: server
Say: WireMock is a library that stands in for another web service. The test tells it how to answer, as the warehouse
  would. And it records every request it receives, so the test can check the call the service made.

## intro: Real PostgreSQL, started by the test
- A library ships the PostgreSQL server itself, inside jars
- The test starts the real database server, on a free port
- Each test gets a fresh, empty PostgreSQL
- No Docker, no install: it runs on any laptop and in continuous integration
Picture: database
Say: To run the real database, the test uses a library called embedded PostgreSQL. It ships the PostgreSQL server
  itself, packed inside ordinary jars, for Mac, Linux and Windows. The test starts the real server on a free port, so
  each test gets a fresh, empty PostgreSQL, and stops it afterwards. That matters here. Databases differ in their SQL
  and in how they handle transactions, so the test runs on the database the shop really uses. And it needs no
  Docker and no install, so it runs on any laptop, and in continuous integration.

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
- Run them on every pull request, never against another team's service
Picture: map
Say: When should you use black-box tests? [pause 1600ms] First, on an untested application, before anything inside it
  changes. They record what it does today, so you can change the code underneath. Keep a few. They are slower than unit
  tests, so test the detailed rules in unit tests. And run them on every pull request, with stand-ins for other teams'
  services, so they never reach a real one.

## intro: What we'll do in the code
- Add the libraries to the build
- Look at the service, its bug and its unit tests
- Set up WireMock, PostgreSQL and the settings file
- Send an order, check what comes out, run it on both versions
Picture: terminal
Say: Here's the plan for the code. We add the libraries to the build. We look at the service, its bug, and its unit
  tests. Then we set up WireMock, PostgreSQL and a settings file. Finally, we send an order, check everything that
  comes out, and run the test on today's code and on the fix.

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
- https://github.com/zonkyio/embedded-postgres — embedded PostgreSQL, with how to add it to a build
- {lessons-repo}/tree/main/lessons/black-box-tests — run this lesson yourself: its test code and examples
- Exercise: place two orders in a row, and check both are kept; the README has the steps and the answer
Picture: globe
Say: To find out more, start with WireMock's guide to checking the calls it received, and the REST Assured user guide.
  The links on screen also take you to the embedded PostgreSQL library, and to this lesson's test code and examples, to run
  yourself. And try the exercise in the README: place two orders in a row, and check that both are kept.
