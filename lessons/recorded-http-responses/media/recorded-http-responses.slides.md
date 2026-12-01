# Slides: recorded HTTP responses

Sources: wiremock.org and github.com/wiremock/wiremock (Apache 2.0 licence; created by Tom Akehurst; recording and
playback described in its documentation, including recording from a target and capturing request headers);
Maven Central (com.github.tomakehurst:wiremock, earliest versions published in 2012); the wiremock/wiremock repository on GitHub (begun on 9 October 2011); RFC 2104 (HMAC, a keyed hash
for signing data); Java Security Standard Algorithm Names (HmacSHA256, which every Java must provide);
github.com/awaitility/awaitility (Awaitility, a Java library that waits until a condition holds, Apache 2.0).

## intro: Recorded HTTP responses
- Rare answers trip the client, and no test tries them
- Recordings copy real answers, personal data included
- The tool: WireMock, which records and replays
Picture: road
Say: In this lesson, we look at recorded HTTP responses: a supplier's real answers, saved, and replayed in tests. The
  tool is WireMock. [pause 600ms] We'll see two problems. A client trips over the answers the supplier rarely gives,
  and no test tries them. And a recording copies a real answer, so it can hold a real person's data. WireMock replays
  the rare answers on demand, and a masking step keeps personal data out of the files.

## intro: Our example: a postcode lookup
- A supplier's web service turns a postcode into a town
- It can say: here is the town, I don't know that postcode, or I'm down
- Our client must handle all three
Picture: map
Say: Our example looks up postcodes, using a supplier's web service, which turns a postcode into a town. The service can
  answer in three ways: here is the town. I don't know that postcode. Or, sorry, I'm down. Our client must handle all
  three.

## intro: Why the bugs hid
- The only test calls the supplier's real service
- It needs the network and an account, so it is skipped
- The real service rarely says unknown, and is seldom down
Picture: magnifier
Say: So why did the client's bugs stay hidden? [pause 1s] Its only test calls the supplier's real service. That needs
  the network and an account, so almost everywhere, the test is skipped. And even where it runs, the real service
  gives the happy answer. It can't be told to say it doesn't know a postcode, or to be down.

## intro: WireMock
- A library that stands in for another web service
- It replays saved answers, rare ones included
- It can also record the real answers, to save them
Picture: server
Say: WireMock is a library that stands in for another web service. It runs a small web server inside the test, and
  answers from saved files, so a test can have any answer it needs, the rare ones included. It can also make those
  files. It records the real service's answers, to save them.

## intro: How recording works
- The recorder sits between the caller and the supplier
- It passes each question on, and keeps the answer
- A masking step runs before each file is saved
Diagram: Recording
Say: Here's how recording works. WireMock's recorder sits between the caller and the supplier. It passes each question
  on, and keeps the question and its answer as a pair. Then a masking step runs on each pair, before it's saved to a
  file beside the tests. Today, that step masks nothing.

## intro: Recordings hold personal data
- A recording copies a real answer
- So it can hold a name, an email address, a password token
- Mask it before it is saved, or it lands in the repository
- A fault in the test tools, not in the client
Picture: camera
Say: That's a second problem, and it's not in the client at all. It's in the test tools: a recording copies a real
  answer. Our supplier's answers name the person who asked, with their email address, and every question carries a
  password token. Saved as recorded, all three land in the repository, beside the tests. So the masking step drops the token, and swaps each name and email address for a
  stand-in. The lesson on masking captured data goes further into how.

## intro: Why we record a stand-in here
- The lesson has no account with a postcode supplier
- So a second WireMock plays the supplier, on this machine
- In your build, the recorder points at the supplier's test service
Picture: twins
Say: In this lesson, the supplier we record is itself a stand-in. There's no account with a real postcode supplier, so a
  second WireMock plays the supplier, on this machine. Each answer it gives names a made-up person. In your own build,
  the recorder points at the supplier's test service instead. Everything else stays the same.

## intro: What the replay test covers
- The real postcode client, inside the frame
- WireMock replays the saved files in place of the supplier
- A known postcode, an unknown one, and an outage
Diagram: Replaying
Say: Then the replay test. The real postcode client is inside the frame. WireMock stands in for the supplier, and
  replays the saved files: a known postcode, an unknown one, and an outage. So the rare answers reach the client on
  every run, with no network and no account.

Include: how-we-build

## closing: When to use recorded responses
- Whenever code calls a service you don't own
- Record the real answers once, then add the rare ones by hand: errors, timeouts, odd data
- Mask every recording before it is saved: no names, emails or passwords
- Check recordings against the real service now and then
- Contract tests do this between teams
Picture: map
Say: When should you use recorded responses? [pause 1600ms] Whenever code calls a service you don't own. Record the real
  answers once, then add the rare ones by hand: errors, slow answers, and odd data. Mask every recording before it is
  saved, so no names, email addresses or passwords reach the files. And check the recordings against the real service
  now and then. Between teams, contract tests do that job.

## closing: Where WireMock came from
- Created by Tom Akehurst, free under the Apache licence
- Public since 2011, and used widely across Java
- It also runs on its own, outside Java, for other languages
Picture: book
Say: Tom Akehurst created WireMock. It's free under the Apache licence, has been public since 2011, and Java teams
  everywhere use it. It also runs on its own, outside Java, so other languages can use it too.

## closing: Find out more
- https://wiremock.org — WireMock, with its documentation
- {lessons-repo}/tree/main/lessons/recorded-http-responses — run this lesson yourself: its test code and examples
- {lessons-repo}/tree/main/lessons/masking-captured-data — the lesson on masking captured data, and keyed substitutes
- Exercise: add a too-many-requests answer by hand, and a test for it; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the WireMock documentation. The links on screen also take you to this lesson's test
  code and examples, to run yourself, and to the lesson on masking captured data. And try the exercise in the README: add a recording of the supplier saying too
  many requests, and check that the client says the supplier is unavailable.
