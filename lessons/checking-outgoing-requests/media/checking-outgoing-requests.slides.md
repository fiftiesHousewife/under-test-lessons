# Slides: checking the requests your code sends

Sources: wiremock.org, its documentation on verifying (the request journal, an in-memory log of the requests WireMock
receives; verify uses the same request matching as stubs; a failed verify throws a VerificationException whose message
shows the expected request beside the closest one received; verify with a count, such as 3) and on request matching
(equalToJson is a semantic match, based on JsonUnit; by default a different array order or an extra field fails);
github.com/wiremock/wiremock (Apache 2.0 licence; created by Tom Akehurst); Maven Central
(com.github.tomakehurst:wiremock, earliest versions published in 2012); the wiremock/wiremock repository on GitHub (begun on 9 October 2011); the IETF's Internet-Draft "The Idempotency-Key
HTTP Header Field" (a request header that makes a POST safe to repeat).

## intro: Checking the requests your code sends
- A shop sends refunds to a payment provider
- Each refund goes out wrong
- Every test passes
Picture: road
Say: Here, we look at checking the requests your code sends to other services, not just the answers it gets back.
  We'll do it with a library called WireMock. [pause 600ms] Here is the problem. A shop sends a refund of 12 pounds 50
  to its payment provider. The request goes out wrong. And every test passes.

## intro: Our example: refunds to a provider
- A shop gives money back to a customer for an order
- It posts the refund to a payment provider, as JSON, in pence
- An Idempotency-Key header names the refund, so one sent twice is paid once
- The provider answers 201 Created, with a refund id
Picture: basket
Say: Our example is a shop that gives money back to customers. For each refund, it posts a request to a payment
  provider: the order's number, and the amount in pence, as JSON. It also sends a header called Idempotency-Key, which
  names the refund. If the same refund arrives twice, say after a timeout and a retry, the provider pays it only once.
  The provider responds with 201, which means successfully created. Its answer holds an id for the refund.

## intro: Why the tests miss it
- Today's client sends the amount in pounds, not pence
- It sends no Idempotency-Key header
- The tests check only the answer that comes back
Picture: magnifier
Say: So why do the tests miss it? [pause 1600ms] Today's client sends the amount in pounds, where the provider expects
  pence. So 12 pounds 50 goes out as 12.5. It sends no Idempotency-Key header either, so a refund sent twice could be
  paid twice. And the tests check only the answer that comes back, never the request that went out.

## intro: WireMock
- A library that stands in for another web service
- The test tells it what to answer
- It keeps every request it receives
- So a test can check those requests
Picture: robot
Say: WireMock is a library that stands in for another web service. It runs a small web server inside the test, and the
  test tells it what to answer. It also keeps every request it receives, in what it calls its request journal. So a
  test can check the requests, as well as the answers.

## intro: What the weak test covers
- The refund client, inside the frame
- WireMock as a stub, with a fixed answer
- The test checks only the id it gets back
Diagram: The weak test
Say: Here's the weak test. The refund client is inside the frame. WireMock stands in for the provider as a stub, a
  stand-in that gives fixed answers. It answers every refund with a 201 and an id. The test checks only that id, so a
  wrong request still passes.

## intro: What the strong test covers
- The same refund client as the weak test
- WireMock keeps each request, as a mock does
- The test checks the request itself
Picture: camera
Say: Now the strong test. It covers the same refund client as the weak test. This time, WireMock works as a mock, a
  stand-in that records how it was called. It keeps every request, where the stub only answered. The test checks the
  request the client really sent: its headers, and its body. So the wrong amount and the missing key fail the test.

Include: how-we-build

## closing: When to check outgoing requests
- Whenever a request changes something you can't undo: money, messages, orders
- Check what the other side relies on: the amount, the keys, the headers
- Only at the edge of your system, for services you don't own
- For your own classes, check results instead of calls
Picture: map
Say: When should you check outgoing requests? [pause 1600ms] Whenever a request changes something you can't undo, such
  as money, messages or orders. Check what the other side relies on: the amount, the keys, and the headers. Do it at the
  edge of your system, for services you don't own. For your own classes, check what they produce, not every call they
  make, or the tests just repeat the code.

## closing: Where WireMock came from
- Created by Tom Akehurst, free under the Apache licence
- Public since 2011, and used widely across Java
- Its JSON matching is built on JsonUnit
Picture: book
Say: WireMock was created by Tom Akehurst, and is free under the Apache licence. It has been public since 2011, and is
  used widely across Java. Its JSON matching is built on another library, JsonUnit.

## closing: Find out more
- https://wiremock.org/docs/verifying/ — WireMock's guide to verifying requests
- https://wiremock.org/docs/request-matching/ — matching headers and bodies, including equalToJson
- https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/ — the Idempotency-Key header
- {lessons-repo}/tree/main/lessons/checking-outgoing-requests — run this lesson yourself: its test code and examples
- Exercise: check the amounts sent for refunds of 1p and £19.99; the README has the steps and the answer
Picture: globe
Say: To find out more, start with WireMock's guides to verifying requests, and to matching headers and bodies. The links
  on screen also describe the Idempotency-Key header, and take you to this lesson's test code and examples, to run
  yourself. And try the exercise in the README: check that refunds of 1 penny and 19 pounds 99 are sent as whole pence.
