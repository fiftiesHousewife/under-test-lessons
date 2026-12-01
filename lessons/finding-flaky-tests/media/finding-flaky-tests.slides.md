# Slides: finding flaky tests

Sources: the Awaitility README and usage guide, github.com/awaitility/awaitility (Apache 2.0 licence; by Johan Haleby;
first released in 2010, on Maven Central as com.jayway.awaitility 1.0 in July 2010, now org.awaitility; waits 10 seconds
and checks every 100 milliseconds unless told otherwise); the JUnit user guide (repeated tests); Martin Fowler,
"Eradicating Non-Determinism in Tests", martinfowler.com, April 2011; John Micco, "Flaky Tests at Google and How We
Mitigate Them", Google Testing Blog, May 2016.

## intro: Finding flaky tests
- A test passes twice
- It fails on its third run
- Then it passes again, with nothing changed
Picture: road
Say: Flaky tests pass on one run and fail on the next. We find them by running a test many times, with JUnit, and fix
  them by waiting for the result, with Awaitility. [pause 600ms] Here is one. A test passes twice. It fails on its
  third run. Then it passes again, and nothing changed in between.

## intro: Our example: order confirmations
- A shop's order desk takes an order and returns at once
- The confirmation email goes a moment later, on a background thread
- In busy continuous integration, the mail server is sometimes slow
Picture: queue
Say: Our example is a shop's order desk. It takes an order and returns at once. The confirmation email goes a moment
  later, on a background thread, so the customer is never kept waiting. In busy continuous integration, the mail server
  is sometimes slow.

## intro: Why the third run fails
- The test sleeps 200 milliseconds, then checks for the email
- On a busy machine, every third email waits 600 milliseconds
- So that run checks too soon
- On a quiet laptop, every run passes
Picture: magnifier
Say: So why does the third run fail? [pause 1600ms] The test places an order, sleeps for 200 milliseconds, and then
  checks that the email has gone. The sleep is a guess. On a busy machine, every third email waits 600 milliseconds, so
  that run checks too soon. On the quiet laptop where the team wrote the test, every run passes. So the team merged it.

## intro: Repeated tests find them
- JUnit's repeated test annotation runs a test many times
- Each run is reported on its own: run 1 of 5, run 2 of 5
- Run once, a flaky test usually passes
Picture: checklist
Say: To find a flaky test, run it many times. JUnit's repeated test annotation does that in one go. It takes a count,
  and reports each run on its own: run 1 of 5, run 2 of 5, and so on. Run once, a flaky test usually passes. Run 5
  times, it shows.

## intro: Awaitility waits for the result
- A small test library that waits for something to happen
- It checks again and again, at an interval you choose
- It goes on the moment the check passes
- It fails after a time limit
Picture: switch
Say: Awaitility is a small test library that waits for something to happen. It checks again and again, at an interval
  you choose. It goes on the moment the check passes, so a quick day stays quick. And if the check still fails at the
  time limit, the test fails, with the reason.

## intro: What the sleeping test covers
- The order desk, the background thread and the mail server
- The test sleeps for a fixed time at the edge
- A slow email falls outside the sleep
Diagram: The sleeping test
Say: Here's the sleeping test. The order desk, the background thread and the mail server are all inside its frame.
  At the edge, the test sleeps for 200 milliseconds, then checks the mail server once. When an email takes longer, the
  check comes too soon, and the test fails.

## intro: What the waiting test covers
- The same order desk, background thread and mail server
- Awaitility checks the mail server every 50 milliseconds
- It goes on once the email has gone
Picture: server
Say: The waiting test covers the same code as the sleeping test: the order desk, the background thread and the mail
  server. Only the waiting differs. Awaitility checks the mail server every 50 milliseconds, for at most 2 seconds, and
  goes on once the email has gone. A slow email only makes the test wait a little longer.

Include: how-we-build

## closing: When to look for flaky tests
- Before a new or changed test is merged: 5 clean runs in a row, in continuous integration
- Repeat it 5 times with JUnit's repeated test annotation
- Or run the whole build 5 times
- When a build fails and passes on a rerun: find the test, don't just rerun it
- In tests of background work, messages or anything with a timeout: wait for the result, never sleep
Picture: map
Say: When should you look for flaky tests? [pause 1600ms] Before you merge a new or changed test, run it 5 times in a
  row, in continuous integration, and let it in only if every run passes. JUnit's repeated test annotation runs it 5
  times in one go, or you can run the whole build 5 times. When a build fails and then passes on a rerun,
  find the test that failed, rather than just rerunning it. And in tests of background work, messages, or anything with
  a timeout, wait for the result. Never sleep and hope.

## closing: Where the ideas came from
- Johan Haleby wrote Awaitility, and first released it in 2010
- Martin Fowler's article on non-deterministic tests, in 2011, called them a virulent infection
- Google reported in 2016 that almost 16 percent of its tests were sometimes flaky
Picture: book
Say: Johan Haleby wrote Awaitility, and first released it in 2010. Martin Fowler's article on non deterministic tests,
  in 2011, warned that they spread like an infection, and advised waiting for a result instead of sleeping. And in 2016,
  Google reported that almost 16 percent of its tests were flaky some of the time.

## closing: Find out more
- https://github.com/awaitility/awaitility — Awaitility, with its getting-started and usage guides
- https://martinfowler.com/articles/nonDeterminism.html — Eradicating Non-Determinism in Tests, by Martin Fowler
- https://testing.googleblog.com/2016/05/flaky-tests-at-google-and-how-we.html — Flaky Tests at Google, by John Micco
- {lessons-repo}/tree/main/lessons/finding-flaky-tests — run this lesson yourself: its test code and examples
- Exercise: place two orders and wait for both confirmations; the README has the steps and the answer
Picture: globe
Say: To find out more, start with Awaitility's project page and its usage guide, and Martin Fowler's article on non
  deterministic tests. The links on screen also take you to this lesson's test code and examples, to run yourself. And
  try the exercise in the README: place two orders at once, and wait for both confirmations, 5 clean runs in a row.
