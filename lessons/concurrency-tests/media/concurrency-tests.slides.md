# Slides: concurrency tests

Sources: Lincheck's README and release notes on GitHub (a framework for testing concurrent code on the JVM by
JetBrains, under the Mozilla Public License 2.0; a fork of Devexperts' Lin-Check; you name a data structure's
operations with @Operation, it generates concurrent scenarios, runs them with stress testing or model checking, and
checks the results against linearizability by default; model checking prints the interleaving that leads to an error;
it found a bug in Java's ConcurrentLinkedDeque; version 4.0 added Lincheck.runConcurrentTest for both kinds of test
and LincheckSettings); Maven Central (org.jetbrains.lincheck:lincheck 4.0, November 2026; the group was
org.jetbrains.kotlinx until 3.0; Lincheck 4.0 loads its agent with net.bytebuddy:byte-buddy-agent); the Lincheck guide
on kotlinlang.org (model checking puts thread switches at shared memory accesses and gives an exact trace; stress
testing leaves the order to the operating system and repeats each scenario); Nikita Koval, Alexander Fedorov, Maria
Sokolova, Dmitry Tsitelov and Dan Alistarh, "Lincheck: A Practical Framework for Testing Concurrent Data Structures on
JVM", Computer Aided Verification (CAV 2023), Lecture Notes in Computer Science 13964, 156-169, Springer, 2023;
Maurice P. Herlihy and Jeannette M. Wing, "Linearizability: A Correctness Condition for Concurrent Objects", ACM
Transactions on Programming Languages and Systems 12(3), 463-492, 1990 (each operation seems to take effect at one
instant between its call and its return); Devexperts' lin-check repository on GitHub (a linearizability checker for
Java, superseded by Lincheck).

## intro: Concurrency tests
- The problem: old code that shares state between threads
- A race: two threads mix their steps, and the result is wrong
- One thread at a time never shows it
- The tool: Lincheck, which tries the orders for you
Picture: road
Say: We're going to look at concurrency tests, with Lincheck. [pause 600ms] Concurrency means many threads running the
  same code at once. Old code often shares state between them, and gets it wrong in ways no ordinary test shows. Lincheck
  is a library from JetBrains that runs your class from several threads in many orders, and prints the order that breaks
  it.

## intro: Our example: a theatre's box office
- Old code that sells the last seats of a show
- Reserve a seat, cancel one, count the seats left
- Customers book from many threads at once
- One seat left, and two customers press buy together
Picture: queue
Say: Our example is old code from a theatre's box office. It sells the last seats of a show. A customer can reserve a
  seat, or cancel one, and the website shows how many seats are left. [pause 600ms] Customers book from many threads at
  once. So what happens when there's one seat left, and two customers press buy at the same moment? [pause 1600ms] Only
  one of them should get it.

## intro: Shared state in old code
- Old code, written when one thread did all the work
- A field that every thread reads and changes
- A race: two threads change it at once, and one change is lost
- It hides for years, then double-books a seat
Picture: bug
Say: Much old code was written when one thread did all the work. It keeps its state in plain fields, and reads and
  changes them in several steps. [pause 600ms] Then the code moves to a web server, where many threads run it at once.
  If two threads run those steps at the same moment, one can undo the other's work. That's called a race. [pause 600ms]
  A race can hide for years, because it needs two threads to meet at exactly the wrong moment. The box office is
  old code like that.

## intro: What the ordinary tests cover
- The box office and its seats, inside the frame
- One call at a time, from one thread
- The steps of two calls never mix
Diagram: The ordinary tests
Say: Why don't ordinary tests find a race? [pause 1s] Here's what they cover. The box office and the seats left are
  inside the frame. The test calls one method, waits for it to finish, then calls the next. The steps of two calls
  never mix, so the race can't happen.

## intro: What the threads test covers
- The same box office and seats as the ordinary tests
- Two real threads, started by the test, book at once
- The order of their steps is left to luck
Picture: dice
Say: A test that starts two threads itself does better. It covers the same box office and seats as the ordinary tests.
  But two real threads call the box office at once. The order of their steps is up to the machine. The window for a
  race is a few nanoseconds. So the test passes almost every run, and a pass proves nothing.

## intro: What an interleaving is
- Each call is a few small steps: read the field, then write it
- Two threads' steps can mix in many orders
- One order of the mixed steps is an interleaving
- A race shows in only a few interleavings
Picture: layers
Say: To find a race, we need the right order of steps. [pause 600ms] Each call to the box office is a few small steps.
  Reserving a seat reads the seats left, then writes the new number. When two threads run at once, their steps can mix
  in many orders. Each order is called an interleaving. [pause 600ms] Most interleavings are harmless. A race shows in
  only a few of them.

## intro: How Lincheck checks the results
- We name the operations: reserve, and the seats left
- Lincheck calls them from two threads, in many interleavings
- It checks each result against the same calls made one at a time
- No such order fits? It prints the interleaving
Picture: scales
Say: That's where Lincheck comes in. We name the operations, and nothing more: no threads, and no expected results.
  Lincheck calls them from two threads, switching between threads at each step, so it tries many interleavings.
  [pause 600ms] Then it checks every set of results. Could the same calls, made one at a time in some order, have given
  them? If so, the code is fine. If no order fits, Lincheck stops, and prints the interleaving that broke it.

## intro: What the Lincheck test covers
- The same box office and seats again
- Lincheck takes the place of the customers
- It tries many interleavings, switching threads between steps
Picture: switch
Say: Here's the Lincheck test. It covers the same box office and seats again, and Lincheck takes the place of the
  customers. It calls the box office from two threads, and switches threads between the steps of each call. So it tries
  many interleavings. It finds the one where both customers get the last seat, and it finds it every run.

Include: how-we-build

## closing: When to use concurrency tests
- Early, before you change old code that threads share
- Caches, counters, pools, queues and in-memory stores
- When code moves from one thread to many
- Alongside ordinary tests, not instead of them
Picture: map
Say: When should you write concurrency tests? [pause 1s] Early: before you change old code that many threads share, so
  you know what it gets wrong today. Look for caches, counters, pools, queues and anything kept in memory. And write them
  whenever code moves from one thread to many. [pause 600ms] Keep your ordinary tests too: they check the answers, and a
  concurrency test checks what happens when calls overlap.

## closing: Where Lincheck came from
- Linearizability: Maurice Herlihy and Jeannette Wing, in 1990
- Lin-Check, a checker for Java from Devexperts
- JetBrains took it on as Lincheck, from 2019
- The paper on Lincheck, by Nikita Koval and others, in 2023
Picture: book
Say: The rule Lincheck checks has a name. Maurice Herlihy and Jeannette Wing called it linearizability, in a paper
  from 1990: every call seems to happen at one moment, between its start and its end. [pause 600ms] Lincheck began as
  Lin-Check, a checker for Java from Devexperts. JetBrains took it on from 2019, and uses it to test Kotlin's own
  concurrent code. Its paper appeared in 2023. It even found a bug in a concurrent queue in Java itself.

## closing: Find out more
- https://github.com/JetBrains/lincheck — Lincheck, its README and examples
- https://kotlinlang.org/docs/lincheck-guide.html — the Lincheck guide
- https://research-explorer.ista.ac.at/record/14260 — the 2023 paper on Lincheck
- https://www.cs.columbia.edu/~wing/publications/HerlihyWing90.pdf — the 1990 paper on linearizability
- {lessons-repo}/tree/main/lessons/concurrency-tests — run this lesson yourself: its test code and examples
- Exercise: write a Lincheck test of cancellations, and find a second race; the README has the steps
Picture: globe
Say: To find out more, follow the links on screen: Lincheck's own pages, its guide, its paper, and the paper that named
  linearizability. And try the exercise in the README: write a Lincheck test of cancellations, and find a second race in
  today's box office.
