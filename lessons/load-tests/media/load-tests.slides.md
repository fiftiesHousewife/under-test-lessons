# Slides: load tests

Sources: Gatling's website and documentation at gatling.io and docs.gatling.io (an open-source load-testing tool under
the Apache License 2.0; simulations written in code; injection profiles, open and closed, with rampConcurrentUsers and
constantConcurrentUsers keeping a number of users in the system at once; assertions on global statistics, such as a
response time percentile or the mean requests per second, which fail the run when false; the Gradle plugin,
io.gatling.gradle on the Gradle Plugin Portal, which adds the gatling source set, src/gatling/java and
src/gatling/resources, and the gatlingRun task; gatling.conf in src/gatling/resources overrides the defaults, among
them the warm-up request to https://gatling.io); the upgrade guide from Gatling 3.9 to 3.10 (Gatling requires Java 11);
the "What's new in 3.7" release notes (a Java DSL, also usable from Kotlin); Gatling's source on GitHub
(github.com/gatling/gatling, and gatling-gradle-plugin; the console summary with the 50th, 75th, 95th and 99th
percentiles; the run checks Maven Central for its latest version); Maven Central (io.gatling:gatling-core-java first
published as 3.7.0, November 2021; Gatling and its Gradle plugin 3.16.1, November 2026, built for Java 11; 3.9.5 the
last 3.9 release); Wikipedia's article on Gatling (started as an open-source project by Stéphane Landelle in 2012,
first stable release 1.0.0 on 13 January 2012; based on Scala and Netty; Gatling Corp formed in 2015); Betsy Beyer,
Chris Jones, Jennifer Petoff and Niall Richard Murphy (editors), Site Reliability Engineering, O'Reilly, 2016, chapter
4, Service Level Objectives (latency is better thought of as a distribution; a simple average can obscure tail
latencies; a high percentile such as the 99th shows a plausible worst case).

## intro: Load tests
- The problem: a service can be quick for one caller, and slow for many
- Ordinary tests send one request at a time, so no queue forms
- A load test sends many at once, and measures every answer
- The tool: Gatling, run from the build
Picture: queue
Say: Load tests show how a service behaves when many people call it at once, and here the tool is Gatling. [pause 600ms]
  A service that answers one caller quickly can slow down badly when many call it at once. Requests queue for something
  they share, and each waits for all those before it. Ordinary tests send one request at a time, so no queue ever forms.
  [pause 600ms] Gatling is an open-source tool that sends a service the requests of many users at once, and measures
  every answer.

## intro: Our example: a shop's price service
- An old service that tells the shop's pages each price
- One request, one price: a tent is C$249.99
- One caller gets an answer in about 20 milliseconds
- In a sale, 30 pages ask at the same moment
Picture: server
Say: Our example is an old price service from an outdoor shop. Every page of the shop's website asks it for the
  price of each product it shows. A tent, for instance, costs 249 Canadian dollars 99. [pause 600ms] Ask it once,
  and the answer comes back in about 20 milliseconds. But in a sale, 30 pages ask at the same moment. How long does
  each one wait then? [pause 1600ms] The tests the service has today never ask.

## intro: What the ordinary tests cover
- The whole price service, inside the frame
- The test code sends one request, then the next
- So no request ever waits for another
Diagram: The ordinary tests
Say: Here's what the ordinary tests cover. The whole price service is inside the frame: its web server, the code that
  answers, and the price list it reads. But the test code sends one request, waits for the answer, then sends the next.
  So no request ever waits for another, and a queue never forms.

## intro: When to use load tests
- Before and after a change to a service many people call
- Before moving a service to new machines or a new framework
- Before an expected rush, such as a sale
- Early, while a slow answer is still cheap to fix
Picture: map
Say: When should you write a load test? [pause 1s] Before and after a change to a service that many people call. Run
  the same load test both times, and you know whether the change made it slower, or less reliable. [pause 600ms] Run
  one before moving a service to new machines, or a new framework. And run one before an expected rush, such as a
  sale. Do it early, while a slow answer is still cheap to fix.

## intro: What a load test does
- Simulated users, each doing what a real caller does
- A ramp: users join a few at a time, up to the full number
- They keep going for a while, not for one request
- Every response time is measured, and every failure counted
Picture: robot
Say: So what does a load test actually do? [pause 1s] It starts simulated users. Each one does what a real caller
  does: here, it asks for a price, then pauses. The users join a few at a time, up to the full number. That's called
  a ramp. [pause 600ms] Then they keep going for a while, not just for one request. All the time, the tool measures
  how long each answer took, and counts every request that failed.

## intro: Gatling
- An open-source tool for load tests
- A simulation: a Java class that describes the users
- It runs from the build, through its Gradle plugin
- It ends with a summary of every response time
Picture: terminal
Say: Gatling, our tool, does all of this, and it's open source. We describe the users in a Java class, which
  Gatling calls a simulation. [pause 600ms] Gatling runs it from the build, through its Gradle plugin.
  At the end, it prints a summary of every response time.

## intro: Reading results: percentiles
- Thousands of response times, sorted from fast to slow
- The 95th percentile: the time 95 of every 100 requests beat
- The 99th: the time 99 of every 100 beat
- The 50th, the median, is the middle one
Picture: table
Say: A load test ends with thousands of response times. How do we read them? [pause 1s] Sort them, from fastest to
  slowest. The 95th percentile is the time that 95 of every 100 requests beat. So if it's 200 milliseconds, only 5
  requests in 100 took longer. The 99th percentile is the time that 99 of every 100 beat. [pause 600ms] And the 50th,
  the median, is the request in the middle.

## intro: Why averages hide the slow ones
- An average mixes the fast and the slow together
- A few very slow answers barely move it
- But every slow answer is a customer waiting
- So limits use percentiles, not averages
Picture: scales
Say: Why not just take the average? [pause 1s] An average mixes the fast answers and the slow ones together. A few
  very slow answers barely move it. [pause 600ms] But every slow answer is a real customer, waiting for a page. A
  percentile shows how slow the slowest answers get. That's why the limits teams agree are percentiles, not averages.

## intro: Agreed limits that fail the build
- The team agrees a limit: 95 of every 100 prices within 200 milliseconds
- Gatling calls a limit an assertion
- After the run, it checks each one, and prints the result
- One broken limit, and the build fails
Picture: boundary
Say: Before the test, the team agrees its limits with the people who use the service. Ours is this. [pause 300ms] 95
  of every 100 prices must come back within 200 milliseconds. [pause 600ms] In Gatling, a limit is called an
  assertion. When the run ends, Gatling checks every assertion, and prints each result with the real value. If any
  limit is broken, the build fails, just as a failing test would fail it.

## intro: What the load test covers
- The same price service as the ordinary tests
- Gatling plays 30 shoppers at once
- Requests queue, and Gatling measures every wait
Picture: queue
Say: Now the load test. It covers the same price service as the ordinary tests. This time, Gatling stands in for the
  shop's pages, and plays 30 shoppers at once. If requests have to take turns anywhere in the service, they queue. And
  Gatling measures how long each one waited.

## intro: What we'll do in the code
- Add Gatling's plugin to the build
- Read today's price service, and run its ordinary tests
- Write a simulation of 30 shoppers, with the agreed limit
- Run it on today's code, then on the fix
Picture: checklist
Say: Here's what we'll do in the code. [pause 600ms] First, we add Gatling's plugin to the build. Then we read
  today's price service, and run the ordinary tests it has now. Next, we write a Gatling simulation: 30 shoppers at
  once, held to the agreed limit. We run it on today's code, and finally on the fix.

Include: how-we-build

## closing: Where Gatling came from
- Started as an open-source project by Stéphane Landelle, in 2012
- Built on Scala and Netty, to run many users from one machine
- Gatling Corp formed in 2015 to develop it
- Simulations written in Java since Gatling 3.7, in 2021
Picture: book
Say: Gatling began as an open-source project in 2012, started by Stéphane Landelle in France. It's built on Scala
  and Netty, so one machine can play many users at once. [pause 600ms] A company, Gatling Corp, formed in 2015 to
  develop it, and Gatling itself stays open source. At first, every simulation was written in Scala. Since Gatling
  3.7, in 2021, you can write them in Java, as we did here.

## closing: Find out more
- https://gatling.io — Gatling's website and documentation
- https://docs.gatling.io/integrations/build-tools/gradle-plugin/ — Gatling's Gradle plugin
- https://docs.gatling.io/concepts/assertions/ — Gatling's assertions
- https://sre.google/sre-book/service-level-objectives/ — why percentiles, from the Site Reliability Engineering book
- {lessons-repo}/tree/main/lessons/load-tests — run this lesson yourself: its test code and examples
- Exercise: add a second limit, at least 150 requests a second, and run it on today's code; the README has the steps
Picture: globe
Say: To find out more, follow the links on screen: Gatling's website, its Gradle plugin, its assertions, and a
  chapter on why percentiles matter. And try the exercise in the README: add a second agreed limit, at least 150
  requests a second, and run it on today's code.
