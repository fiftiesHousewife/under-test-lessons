# Slides: capturing what an old service receives and sends

Sources: github.com/zalando/logbook, its README (an extensible Java library for complete request and response logging
on client and server side; MIT licence, copyright Zalando SE; Java 17 or higher; support for Servlet containers,
Apache's HTTP client and OkHttp; its phases: conditional, filtering, formatting and writing; the default filters: the
Authorization header, the access_token query parameter, and access_token and refresh_token in JSON bodies); Logbook's
source for version 4.2.0 (HeaderFilters.authorization replaces the Authorization header's value with XXX;
LogbookCreator and DefaultLogbookFactory use the default header filter only when no header filter is given, so one
given header filter replaces it; JsonBodyFilters.replaceJsonStringProperty); Maven Central (org.zalando:logbook-core,
first published in 2015); approvaltests.com and the ApprovalTests Java repository (an approved file, and a received
file when a result differs); Michael Feathers, Working Effectively with Legacy Code (2004), which named
characterisation tests.

## intro: Capturing an old service's traffic
- We record what an old service receives and sends
- The recording keeps the callers' tokens
- And the customers' email addresses
Picture: road
Say: The next stop on the journey is capturing what an old service receives and sends, so the recording can become a
  test. We do it with two libraries, Logbook and ApprovalTests. [pause 600ms] Here is what can go wrong. We switch the
  recording on, and it keeps the callers' secret tokens, and the customers' email addresses, as they are.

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

## intro: Logbook
- A library that writes down every request and answer
- On the way in: a filter in the web server
- On the way out: a hook in the HTTP client
- Its filters change each message before it is written
Picture: camera
Say: Logbook is a library that writes down every request and answer a Java service handles. It records from inside the
  service. On the way in, it is a filter in the web server, in front of every request. On the way out, it is a hook in
  the HTTP client. Its filters can change each message before Logbook writes it. One filter can hide a header, for example.

## intro: Why the recording keeps the secrets
- Logbook hides the Authorization header by default
- Today's set-up gives it a header filter of its own
- That filter replaces the default one
- And nothing touches the email in the bodies
Picture: magnifier
Say: So why does the recording keep the secrets? [pause 1600ms] Out of the box, Logbook hides the Authorization header.
  But today's set-up gives it a header filter of its own, to drop the headers that change on every run. That filter
  replaces the default one, so Logbook writes the tokens as they are. And nothing touches the email address in the
  bodies.

## intro: ApprovalTests
- A library that compares a whole output with an approved file
- A person checks the output once, and approves it
- When a run differs, it writes a received file beside it
Picture: files
Say: ApprovalTests is a library that compares a whole output with a saved copy, the approved file. A person checks the
  output once, and approves it. After that, each run compares its output with the approved file, line for line. When
  they differ, ApprovalTests writes the new output beside it, as a received file, and the test fails.

## intro: What the weak test covers
- The old service, with Logbook at both edges
- A stub answers as the loyalty provider
- It counts the entries, and never reads them
Diagram: The weak test
Say: Here's the weak test. The old service is inside the frame, with Logbook at both of its edges, and the recording
  too. A stub answers as the loyalty provider, with the same points every time. The test counts the entries in the
  recording. It never checks what they say, so the secrets don't fail it.

## intro: What the strong tests cover
- The same service, inside the same frame
- One test lists every secret in the recording
- One compares the whole recording with the approved file
Diagram: The strong tests
Say: The strong tests cover the same service, in the same frame. Only the checks differ. One lists every secret the
  recording holds, and expects none. The other compares the whole recording with its approved file. So a token or an
  email address in the recording fails them both.

Include: how-we-build

## closing: When to capture with Logbook
- Before changing an old service with no record of what it receives and sends
- In a test environment first, where a proxy can't sit in front of the service
- Filter secrets and personal data at source, and check the recording holds none
- Keep the examples a person has checked as approved files, and change them only on purpose
Picture: map
Say: When should you capture with Logbook? [pause 1600ms] Before you change an old service with no record of what it
  receives and sends. Start in a test environment, especially where a proxy can't sit in front of the service. Filter
  secrets and personal data at source, and have a test check that the recording holds none. Keep the examples a person
  has checked as approved files, and change them only on purpose, in a pull request a reviewer checks.

## closing: Where Logbook came from
- Written at Zalando, free under the MIT licence
- Published on Maven Central since 2015
- Its current line needs Java 17
- Approved files come from ApprovalTests
- Michael Feathers named characterisation tests in 2004
Picture: book
Say: Logbook was written at Zalando, and is free under the MIT licence. It has been published since 2015, and its
  current line needs Java 17 or later. The approved files come from ApprovalTests. Recording what code does today, so
  that any change shows up, is what Michael Feathers called a characterisation test, in his 2004 book, Working
  Effectively with Legacy Code.

## closing: Find out more
- https://github.com/zalando/logbook — Logbook's guide: its integrations, filters, formatters and writers
- https://approvaltests.com — ApprovalTests, for approved files
- {lessons-repo}/tree/main/lessons/capturing-with-logbook — run this lesson yourself: its test code and examples
- Exercise: approve the recording for a customer the service doesn't know; the README has the steps and the answer
Picture: globe
Say: To find out more, start with Logbook's guide, which lists its integrations, filters, formatters and writers. The
  links on screen also take you to ApprovalTests, and to this lesson's test code and examples, to run yourself. And try
  the exercise in the README: approve the recording for a customer the service doesn't know.
