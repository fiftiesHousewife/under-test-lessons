# Slides: slow and failing dependencies

Sources: wiremock.org, its documentation on simulating faults (withFixedDelay holds a response back for a set number of
milliseconds; random delays and chunked dribble delays; the faults EMPTY_RESPONSE, a completely empty response;
MALFORMED_RESPONSE_CHUNK, an OK status, then garbage, then the connection closed; RANDOM_DATA_THEN_CLOSE; and
CONNECTION_RESET_BY_PEER, the connection closed so the client gets "connection reset by peer", working properly only on
Unix-like systems); github.com/wiremock/wiremock (Apache 2.0 licence; created by Tom Akehurst); Maven Central
(com.github.tomakehurst:wiremock, earliest versions published in 2012); the wiremock/wiremock repository on GitHub (begun on 9 October 2011); the Java documentation for
java.net.http.HttpRequest.Builder (timeout: without one, a request blocks forever; with one, an HttpTimeoutException);
github.com/Shopify/toxiproxy ("a TCP proxy to simulate network and system conditions for chaos and resiliency
testing", MIT licence, used in Shopify's development and test environments since 2014; latency, timeout, reset_peer
and other toxics); java.testcontainers.org/modules/toxiproxy (the Testcontainers module that runs it); pragprog.com,
Release It! by Michael Nygard (second edition 2018; its stability patterns include Timeouts and Circuit Breaker).

## intro: Slow and failing dependencies
- The problem: A slow supplier holds up the shop
- The fix: make the supplier fail, on purpose
- The tool: WireMock
Picture: road
Say: Old code often calls other web services, and they can be slow, or fail. WireMock is a library that stands in for
  another web service. We'll see a slow supplier hold up the whole shop. Then WireMock makes the supplier slow or broken
  on purpose, so the test can check what the shop does.

## intro: Our example: checking a supplier's stock
- A shop asks its supplier how many kettles are in stock
- The supplier answers with the number, as JSON
- When the supplier can't say, the shop shows "we'll confirm by email"
- It must never keep the customer waiting, or show an error page
Picture: basket
Say: Our example is an online shop. Before it gives a delivery date, it asks its supplier how many of an item are in
  stock, say kettles. The supplier answers with a number, as JSON. When the supplier can't say, the shop should tell the
  customer it will confirm by email. It must never keep the customer waiting, or show them an error page.

## intro: Why a slow supplier hurts the shop
- Today's stock client sets no timeout
- So when the supplier is slow, the shop waits for ever
- A dropped connection becomes an error page
- The tests' stand-in supplier always answers at once
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] Today's stock client sets no timeout, no limit on how long it waits. So
  when the supplier is slow, the shop waits for ever, and so does the customer. When the connection drops, the client
  passes the error on, and the customer gets an error page. Yet the tests pass. Their stand-in supplier always answers
  at once.

## intro: WireMock
- A library that stands in for another web service
- The test tells it what to answer
- It can also answer late, or break the connection
- So a test can make the supplier fail, on purpose
Picture: robot
Say: Let's look at WireMock more closely. It runs a small web server inside the test, in place of the supplier, and
  the test tells it what to answer. It can also answer late, or break the connection in several ways. So a test can
  make the supplier slow or broken, on purpose, and check what the shop does.

## intro: What the weak tests cover
- The stock client and Java's HTTP client, inside the frame
- WireMock as a stub supplier, which answers at once
- Nothing ever makes the client wait
Diagram: The weak tests
Say: Here's what the weak tests cover. The stock client is inside the frame, with Java's HTTP client, which sends the
  request. WireMock stands in for the supplier, as a stub. It answers at once, with 12 kettles, or with an outage. So
  nothing ever makes the client wait.

## intro: What the strong tests cover
- The same stock client and HTTP client as the weak tests
- WireMock answers late, trickles the answer in, or breaks the connection
- The test allows the shop 3 seconds
Picture: plug
Say: Now the strong tests. They cover the same code as the weak tests: the stock client, and Java's HTTP client. This
  time, WireMock answers 5 seconds late, sends the answer a little at a time, or breaks the connection. The test allows
  the shop 3 seconds, and expects a clear answer: supplier unavailable. A client with no timeout can't give one.

Include: how-we-build

## closing: When to test failing dependencies
- For every call your code makes to a service it doesn't own
- In discovery: find each call with no timeout, and decide what it should do
- Then a test per fault: too slow, trickling in, a dropped connection, a broken answer
- Keep the delays short, so the tests stay fast
Picture: map
Say: When should you test slow and failing dependencies? [pause 1600ms] For every call your code makes to a service it
  doesn't own. While you are still finding your way round old code, look for each call with no timeout, and agree what
  it should do when the other side fails. Then write a test for each fault: too slow, an answer that trickles in, a
  dropped connection, and a broken answer. Keep the delays short, so the tests stay fast.

## closing: Where it came from, and what comes next
- Timeouts and circuit breakers: stability patterns from Michael Nygard's book Release It!
- WireMock: created by Tom Akehurst, free under the Apache licence, public since 2011
- Next, Toxiproxy: a proxy between real services that adds delay or cuts connections
- From Shopify, MIT licence, and it runs in a container, through Testcontainers
Picture: book
Say: Timeouts, and circuit breakers that stop calling a failing service for a while, are stability patterns from Michael
  Nygard's book, Release It! Tom Akehurst created WireMock, and it has been public since 2011. The next step is
  Toxiproxy, from Shopify. It sits between real services, such as your code and a real database, and adds delay, or cuts
  the connection. It runs in a container, so those tests go with the container tests.

## closing: Find out more
- https://wiremock.org/docs/simulating-faults/ — WireMock's guide to delays and faults
- https://github.com/Shopify/toxiproxy — Toxiproxy, for network faults between real services
- https://java.testcontainers.org/modules/toxiproxy/ — Toxiproxy in a container, from a Java test
- {lessons-repo}/tree/main/lessons/slow-and-failing-dependencies — run this lesson yourself: its test code and examples
- Exercise: try WireMock's fourth fault, random bytes instead of an answer; the README has the steps and the answer
Picture: globe
Say: To find out more, start with WireMock's guide to delays and faults. The links on screen also lead to Toxiproxy, and
  to running it from a Java test, and take you to this lesson's test code and examples, to run yourself. And try the
  exercise in the README: make the supplier send random bytes, and check the shop still says it is unavailable.
