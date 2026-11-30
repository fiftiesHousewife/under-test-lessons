# Load tests

**Send an old service the requests of many callers at once, for a while, and fail the build when its response times
break the agreed limit.**

A service that answers one caller quickly can slow down badly when many call it at once: requests queue for a lock, a
connection or a pool, and each waits for all those before it. Ordinary tests send one request at a time, so no queue
ever forms. A load test runs simulated users together, measures every response time, and checks the results against limits
the team agreed. Run before and after a change, it shows whether the change made the service slower or less reliable
under load. [Gatling](https://gatling.io), an open-source load-testing tool (Apache License 2.0), describes the users in
Java code, a simulation, runs them from Gradle through its plugin, and ends the run with a failure when an assertion,
one of the agreed limits, is broken.

## Run the example

```bash
./gradlew :lessons:load-tests:test -Pcode=today       # today's price service: all 3 ordinary tests pass, one request at a time
./gradlew :lessons:load-tests:loadTest -Pcode=today   # today's service under load: its 95th percentile breaks the 200 ms limit, and the build stops
./gradlew :lessons:load-tests:loadTest                # the fixed service under the same load: well within the 200 ms limit
```

The example is an old shop's price service: its web pages ask it for a product's price, `GET /prices/tent`, and it
answers in Canadian cents. It runs on the JDK's own small web server, with 50 worker threads, so many requests can be
answered at once.

- [`TodaysPriceHandler`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/load/today/TodaysPriceHandler.java)
  is today's code: it reads the price list again for every request, about 20 ms, into one map every request shares.
  So that two requests never fill the map at once, the whole handler is `synchronized`: requests take turns. One
  caller waits 20 ms. Thirty callers wait for each other.
- [`PriceServiceTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/load/PriceServiceTest.java)
  is the "before": the ordinary tests. A tent's price, a product that isn't sold, and five prices in a row within a
  second. They pass on today's code, because no request ever waits for another.
- [`PriceSimulation`](example/src/gatling/java/io/github/fiftieshousewife/undertest/techniques/load/PriceSimulation.java)
  is the "after": a Gatling simulation, in the plugin's own source set, `src/gatling/java`. Thirty shoppers at once,
  each asking for a price and pausing for 100 ms, ramped up over 5 seconds and held for 10 more. Its assertion is the
  agreed limit: 95 of every 100 requests, the 95th percentile, come back within 200 ms.
- [`PriceHandler`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/load/fixed/PriceHandler.java)
  is the fix: it reads the price list once, when the service starts, into a map no request changes, so no request
  waits for another.

On today's code, Gatling's summary shows 580 to 640 requests in 16 seconds, 36 to 40 a second, and a 95th percentile
of 620 to 730 ms across the runs made for this lesson: each request queues behind the others, about 20 ms each, and
even the median is over 600 ms. On the fix, the same 30 shoppers make about 3,700 requests, about 230 a second, and
the 95th percentile is 1 ms in every run. Gatling prints each assertion with its result and the actual value, and the
build fails when one is false. Its full report, with charts of response times over the run, is in
`example/build/reports/gatling/`.

[The build](example/build.gradle.kts) runs the simulation with its own task, `loadTest`, rather than the plugin's
`gatlingRun`: the plugin's task runs Gatling on the Java that runs Gradle, and the lesson is built for Java 25. The task
uses the plugin's own settings for Gatling's Java, and ends in one line when a limit is broken. `./gradlew check` runs
the exercise's answer, with both limits, on the fixed service, about 20 seconds, so the simulations can't stop working
unnoticed; the load test of today's code runs only when asked for.
[`gatling.conf`](example/src/gatling/resources/gatling.conf) turns off Gatling's warm-up request to its own website and
the table it prints every five seconds, and [`logback.xml`](example/src/gatling/resources/logback.xml) keeps its
logging to warnings. At the start of a run, Gatling asks Maven Central for its latest version number, to print a notice
if there is one; inside a company the question fails after a second, and the run carries on.

## Exercise

The team also agreed a second limit: at the busiest times, the price service must answer at least 150 requests a
second.

1. Add a second assertion to [`PriceSimulation`](example/src/gatling/java/io/github/fiftieshousewife/undertest/techniques/load/PriceSimulation.java),
   on the mean number of requests a second, Gatling's `requestsPerSec()`.
2. Run it against today's service, and read both assertions' results.
3. Compare with the answer, [`PriceAnswerSimulation`](example/src/gatling/java/io/github/fiftieshousewife/undertest/techniques/load/answer/PriceAnswerSimulation.java),
   which runs against today's service with:

```bash
./gradlew :lessons:load-tests:loadTest -Pcode=answer   # today's service: far fewer requests a second than the 150 agreed, and the 200 ms limit broken too
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/load-tests.html) (its source is
  [`media/load-tests.deck.html`](media/load-tests.deck.html)). Arrow keys move between slides, N shows the speaker
  notes, and printing gives one slide per page.

## When to use it

- **Before and after a change to a service many people call,** with the same load and the same limits, so a change
  that makes it slower or less reliable fails the build before it ships.
- **Before moving a service:** to new machines, a new framework or the cloud, to know how it behaves today.
- **Before an expected rush,** such as a sale or the end of a month, with as many users as the rush will bring.
- **Agree the limits first,** with the people who run the service and the people who use it: a percentile of
  response times, the share of failed requests, and the requests a second it must handle. Never an average alone: a
  few very slow requests barely move it.
- **Keep the run short and the margins wide** when it runs in a build: a fixed number of users for a fixed time, on a
  machine of its own where you can, and limits far from the results of a healthy run. Longer runs, at full size,
  belong on a copy of production.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of Gatling built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| Gatling, and its Gradle plugin | 3.9.5 | 3.16.1 |

Gatling 3.10 moved to Java 11; Gatling 3.16 is still built for it. Simulations written in Java need Gatling 3.7 or
later: before it, they were written in Scala. The ordinary tests use `HttpClient` as a resource (Java 21; before it,
leave out the `try`).

## Find out more

- [Gatling](https://gatling.io), its [source and history](https://github.com/gatling/gatling), and its
  [Gradle plugin](https://docs.gatling.io/integrations/build-tools/gradle-plugin/)
- Gatling's guides to [injecting users](https://docs.gatling.io/concepts/injection/) and to
  [assertions](https://docs.gatling.io/concepts/assertions/)
- Betsy Beyer, Chris Jones, Jennifer Petoff and Niall Richard Murphy (editors), *Site Reliability Engineering*
  (2016), [chapter 4, Service Level Objectives](https://sre.google/sre-book/service-level-objectives/): why
  percentiles, not averages, describe response times
- The toolkit's [differential testing technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/differential-testing/technique.yaml),
  the nearest to load tests: the old version and the new compared, here on how they behave under load
