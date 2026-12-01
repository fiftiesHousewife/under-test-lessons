# Slides: approval tests of an old service's traffic

Sources: github.com/zalando/logbook, its README (an extensible Java library for complete request and response logging
on client and server side; MIT licence, copyright Zalando SE; Java 17 or higher; support for Servlet containers,
Apache's HTTP client and OkHttp; its phases: conditional, filtering, formatting and writing; the default filters: the
Authorization header, the access_token query parameter, and access_token and refresh_token in JSON bodies); Logbook's
source for version 4.2.0 (HeaderFilters.authorization replaces the Authorization header's value with XXX;
LogbookCreator and DefaultLogbookFactory use the default header filter only when no header filter is given, so one
given header filter replaces it; JsonBodyFilters.replaceJsonStringProperty); Maven Central (org.zalando:logbook-core,
first published in 2015); approvaltests.com and the ApprovalTests Java repository (an approved file, and a received
file when a result differs); Michael Feathers, Working Effectively with Legacy Code (2004), which named
characterisation tests; Llewellyn Falco's ApprovalTests (Apache licence), with ports for many languages.

## intro: Approval tests of an old service's traffic
- Capture what an old service receives and sends
- A person checks the capture once, and approves it
- Every later run must match it, line for line
Picture: road
Say: An approval test pins down what code does by keeping a checked copy of its output. Here, the output is an old
  service's traffic. We capture every request and answer the service handles. A person checks that capture once, and approves it. From then on, every run must match it, line for
  line, so any change in what the service does shows up. [pause 600ms] Before we can keep a capture, though, we have to
  deal with what real traffic carries: secrets, and personal data.

## intro: Our example: an old customer service
- Callers ask it for a customer, with their own token in an Authorization header
- It asks a loyalty provider for the customer's points, posting their email address, with its own key
- It answers with the customer's email, tier and points, as JSON
- Before we change it, we record what it receives and sends
Picture: server
Say: Our example is an old customer service. Callers ask it for a customer, and send their own token in a header called
  Authorization. To answer, the service asks a loyalty provider how many points the customer has. It posts the
  customer's email address, with its own key. Then it answers with the customer's email, loyalty tier and points, as
  JSON. There is no record of what it receives and sends. So, before we change it, we record every request and answer.

## intro: ApprovalTests
- A library that compares a whole output with an approved file
- When a run differs, it writes a received file beside it, and the test fails
- To approve the change, a person renames the received file
- Approved files sit beside the tests, and are reviewed like code
Picture: files
Say: ApprovalTests is a library that compares a whole output with a saved copy, the approved file. A person checks the
  output once, and approves it. After that, each run compares its output with the approved file, line for line. When
  they differ, the test fails, and ApprovalTests writes the new output beside it, as a received file. If the change
  is right, a person approves it, by renaming the received file as the approved file. Approved files sit beside the
  tests, so a pull request shows every change to them, and a reviewer reads it like code.

## intro: What changes on every run
- A date, a host, a request's id, a timing
- Left in, no two captures ever match
- So we remove them before comparing
- Here at capture; ApprovalTests' scrubbers can do it too
Picture: dice
Say: Some things change on every run: the date, the host, an id for each request, how long it took. Left in, no two
  captures would ever match, and the test would always fail. So we remove them before comparing. Here, the capture
  leaves them out. ApprovalTests can also do it, with a scrubber, which replaces each one with a fixed placeholder.

## intro: The catch: real traffic holds secrets
- A capture copies real requests and answers
- So it holds callers' tokens, keys, names and email addresses
- An approved file is kept, shared and reviewed: none of that may be in it
- Remove them as the traffic is captured, before anything is written
Picture: camera
Say: Here's the catch. A capture copies real requests and answers. So it holds the callers' tokens, the service's
  keys, and customers' names and email addresses. And an approved file is kept beside the tests, shared, and reviewed
  by people who should never see any of that. So the secrets and the personal data have to go as the traffic is
  captured, before anything is written. The lesson on masking captured data covers how to mask personal data so tests
  still work. Here, we look at where.

## intro: Logbook
- A logging library, not a test library: it runs in the service itself
- It writes down every request and answer, from inside the service
- Its filters change each message before it is written
Picture: plug
Say: To capture the traffic, we use Logbook. It's a logging library, not a test library. It runs inside the service
  itself, and writes down every request and answer the service handles: on the way in, as a filter in the web server,
  and on the way out, as a hook in the HTTP client. Its filters change each message before Logbook writes it. That's
  where the secrets come out.

## intro: Why the capture keeps the secrets
- Out of the box, Logbook hides the Authorization header
- Today's set-up removes the headers that change every run
- A header filter of our own replaces Logbook's: the tokens show
- Nothing hides the email address in the bodies
Picture: bug
Say: Today, though, the capture keeps the secrets. Why? [pause 1600ms] A header is a named line at the top of a
  request or an answer. The Authorization header carries the caller's token. Out of the box, Logbook hides it. But
  today's set-up gives Logbook a header filter of its own, to remove the headers that change on every run. Here is the
  catch. When we give Logbook a header filter of our own, it uses ours in place of its own. So nothing hides the
  tokens any more. And no filter at all touches the email address in the bodies.

## intro: What the tests cover
- The old service, with Logbook at both edges
- A stub answers as the loyalty provider
- The recording, inside the frame too
Diagram: The tests
Say: Here's what the tests cover. The old service is inside the frame, with Logbook at both of its edges, and the
  recording too. A stub answers as the loyalty provider, with the same points every time. The weak test and the strong
  tests all cover these same parts. What differs is how much of the recording each one reads.

## intro: Why the leak goes unnoticed
- The leak is a bug in today's set-up
- Today's test checks that each entry is there
- It never reads them, so the leak passes
- The strong tests read every line, so the leak fails
Picture: checklist
Say: Let's keep two things apart. [pause 600ms] The leak is a bug, in how today's set-up builds Logbook. The weak test
  is why it goes unnoticed. It checks that the recording has an entry for each request and answer. It never reads what
  the entries say, so the tokens and the email address pass. The strong tests read every line. So the same leak fails
  them both.

Include: how-we-build

## closing: When to use approval tests of traffic
- Before changing an old service with no record of what it does
- Capture its traffic, remove secrets and personal data, and approve it
- Then every change to what it receives or sends shows up as a diff
Picture: map
Say: When should you use approval tests of traffic? [pause 1600ms] Before changing an old service with no record of what
  it does. Capture its traffic, take out the secrets and the personal data, and approve what's left. After that,
  every change to what the service receives or sends shows up as a difference, for a person to approve or fix.

## closing: Logbook with Log4j 2 and Lombok
- Logbook logs through SLF4J, as Lombok's `@Slf4j` does
- Log4j 2 writes both, where its settings file says
- Its filters keep secrets out of production logs too
Picture: server
Say: One last note, for services that log with Lombok and Log4j 2. Logbook logs through SLF4J, Java's common interface
  for logging, just as Lombok's logging annotation does. So Log4j 2 writes both, and its settings file says where each
  line goes. Logbook writes at the TRACE level: switched off, it records nothing. If you keep Logbook in production,
  the same filters keep secrets out of your logs. The README shows the settings.

## closing: Where the tools came from
- ApprovalTests: Llewellyn Falco's library, for Java and many other languages
- Logbook: written at Zalando, free under the MIT licence
- Michael Feathers named characterisation tests in 2004
Picture: book
Say: ApprovalTests is Llewellyn Falco's library, and it exists for Java and many other languages. Logbook was written
  at Zalando, and is free under the MIT licence. Recording what code does today, so that any change shows up, is what
  Michael Feathers called a characterisation test, in his 2004 book, Working Effectively with Legacy Code.

## closing: Find out more
- https://approvaltests.com — ApprovalTests, with its guides to approving and scrubbing
- https://github.com/zalando/logbook — Logbook's guide: its integrations, filters, formatters and writers
- {lessons-repo}/tree/main/lessons/masking-captured-data — the lesson on masking captured data
- {lessons-repo}/tree/main/lessons/capturing-with-logbook — run this lesson yourself: its test code and examples
- Exercise: approve the capture for a customer the service doesn't know; the README has the steps and the answer
Picture: globe
Say: To find out more, start with ApprovalTests' guides, to approving and to scrubbing. The links on screen also take
  you to Logbook's guide, to the lesson on masking captured data, and to this lesson's test code and examples, to run
  yourself. And try the exercise in the README: approve the capture for a customer the service doesn't know.
