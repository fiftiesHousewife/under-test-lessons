# Concurrency tests

**Run an old class from many threads at once, in many orders of their steps, and find the state it shares unsafely.**

Old code often keeps its state in plain fields, written when one thread did all the work, and reads and changes them
in several steps. Once many threads run it, two can mix those steps and lose a change: a race. Ordinary tests call one
method at a time, so the steps never mix; a test that starts threads itself leaves their order to the machine, and
passes almost every run. [Lincheck](https://github.com/JetBrains/lincheck), a library from JetBrains for testing
concurrent code on the JVM (Mozilla Public License 2.0), runs from a JUnit test. You name the operations; Lincheck calls
them from several threads, switching threads between their steps, and checks each set of results against the same
calls made one at a time. When no one-at-a-time order could give them, it prints the interleaving, the order of steps,
that broke the code.

## Run the example

```bash
./gradlew :lessons:concurrency-tests:test -Pcode=today   # today's box office: the ordinary tests pass, and Lincheck finds both customers getting the last seat
./gradlew :lessons:concurrency-tests:test                # the fixed box office: every interleaving fits a one-at-a-time order, and all 5 tests pass
```

The example is an old box office selling the last seats of a show: reserve a seat, cancel one, and count the seats
left, from many threads at once. Its contract is
[`BoxOffice`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/concurrency/BoxOffice.java): each
method behaves as if the calls came one at a time.

- [`TodaysBoxOffice`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/concurrency/today/TodaysBoxOffice.java)
  is today's code: the seats left are a plain field, and reserving checks there's a seat, then takes it, in two steps.
- [`BoxOfficeExamplesTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/concurrency/BoxOfficeExamplesTest.java)
  is the "before": one customer at a time, the last seat to one of them, a cancelled seat back on sale. It passes.
- [`BoxOfficeThreadsTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/concurrency/BoxOfficeThreadsTest.java)
  starts two threads itself, which wait at a gate and reserve the last seat together. The race needs one thread to
  run between the other's two steps, a window of nanoseconds, so it passed every run while this lesson was made.
- [`BoxOfficeLincheckTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/concurrency/BoxOfficeLincheckTest.java)
  is the "after": the operations, marked `@Operation`, and Lincheck's model checking, which switches threads at each
  read and write of shared state. Ten random mixes of calls, each starting with the seat for sale, are enough.
- [`FixedBoxOffice`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/concurrency/fixed/FixedBoxOffice.java)
  is the fix: the seats left are an `AtomicInteger`, and reserving checks and takes a seat in one atomic update.

On today's code Lincheck reports that both threads' `reserve()` returned true, with one seat. Its interleaving shows
why: thread 2 reads one seat left, Lincheck switches threads, thread 1 reserves the seat, and thread 2 carries on and
takes another, leaving -1. Model checking explores interleavings in a fixed order, so it prints the same one every run.
Lincheck's report goes on with a detailed trace, the same steps with each one's file and line;
[`ShortLincheckFailures`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/concurrency/ShortLincheckFailures.java),
a small JUnit extension, ends the message before it, and keeps the whole report as the failure's cause in the test
report.

Lincheck rewrites the code under test as it loads, through an agent it attaches to the running test with Byte Buddy.
Locked-down machines refuse that attach ("Could not self-attach to current VM"), so
[the build](example/build.gradle.kts) starts the tests with the agent already in place, from Byte Buddy's own agent
jar, which Lincheck depends on.

## Exercise

Today's box office has a second race, in cancelling: it reads the seats left and writes one more, in two steps.

1. Add a Lincheck test beside [`BoxOfficeLincheckTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/concurrency/BoxOfficeLincheckTest.java)
   for a sold-out show, with two operations: cancel, and the seats left.
2. Run it against today's box office, and read the interleaving it prints.
3. Compare with the answer, [`CancelAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/concurrency/answer/CancelAnswerTest.java),
   which runs against today's box office with:

```bash
./gradlew :lessons:concurrency-tests:test -Pcode=answer   # today's box office: two cancellations made together leave 1 seat, not 2
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/concurrency-tests.html) (its source
  is [`media/concurrency-tests.deck.html`](media/concurrency-tests.deck.html)). Arrow keys move between slides, N
  shows the speaker notes, and printing gives one slide per page.

## When to use it

- **Early, before you change old code that threads share:** caches, counters, pools, queues and in-memory stores.
- **When code moves from one thread to many,** such as a desktop or batch program turned into a web service.
- **Instead of a test that starts threads itself:** it passes by luck, and a pass proves nothing.
- **Alongside ordinary tests,** not instead of them: they check the answers, and a concurrency test checks what
  happens when calls overlap.
- **Keep the scenarios small:** two threads and a few operations each find a race like this one in seconds. Choose
  model checking to get the interleaving; Lincheck's other strategy, stress testing, leaves the order to the operating
  system and repeats each mix of calls many times, so it reports wrong results without the steps behind them.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; Lincheck's classes are built for Java 8, so the same version runs on Java 8 and Java 11.
Leave out the build's `--sun-misc-unsafe-memory-access=allow`, which Java 23 and later know.

| Library | On Java 8 | On Java 11 |
|---|---|---|
| Lincheck | 4.0 | 4.0 |

Before Lincheck 3.0 its group was `org.jetbrains.kotlinx` and its package `org.jetbrains.kotlinx.lincheck`; before
4.0 a test chose its strategy with `ModelCheckingOptions`, now deprecated. The tests use `Thread.ofPlatform()` (Java
21; use `new Thread(customer)` and `start()`).

## Find out more

- [Lincheck](https://github.com/JetBrains/lincheck), its README and examples, and
  [the Lincheck guide](https://kotlinlang.org/docs/lincheck-guide.html)
- Nikita Koval, Alexander Fedorov, Maria Sokolova, Dmitry Tsitelov and Dan Alistarh,
  [Lincheck: A Practical Framework for Testing Concurrent Data Structures on JVM](https://research-explorer.ista.ac.at/record/14260)
  (2023)
- Maurice Herlihy and Jeannette Wing, [Linearizability: A Correctness Condition for Concurrent Objects](https://www.cs.columbia.edu/~wing/publications/HerlihyWing90.pdf)
  (1990), the rule Lincheck checks: every call seems to happen at one moment between its start and its end
- [jcstress](https://github.com/openjdk/jcstress), OpenJDK's harness for testing the Java memory model, a separate
  tool for lower-level questions
- The toolkit's [property-based testing technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/property-based-testing/technique.yaml),
  the nearest to concurrency tests: generated cases, with a rule checked against each
