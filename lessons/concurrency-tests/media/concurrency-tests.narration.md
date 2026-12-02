# Narration: concurrency tests

One item per scene of [concurrency-tests.scenes](concurrency-tests.scenes). The intro and closing slides have their
own narration, in [concurrency-tests.slides.md](concurrency-tests.slides.md). Written to be spoken.

1. Step one. Add Lincheck to the version catalogue.
2. Step two. Add it to the lesson, as a test dependency: only the tests need it.
3. Step three, for machines that are locked down. Lincheck changes the code under test as it loads, so it can switch
   threads between its steps. To do that, it attaches an agent to the running test. Many company machines refuse
   that. So the tests start with the agent already in place, from the Byte Buddy jar that Lincheck brings with it.
4. Let's start with the code under test, so we know what each thread does. This is today's box office. The seats left
   are a plain number, shared by every thread. Nothing stops two threads changing it at once.
5. Reserving a seat takes two steps. First, it checks there's a seat left. Then it takes one away, and says yes.
   [pause 600ms] Each step is safe on its own. The danger is another thread running between them. Two customers can
   both pass the check before either takes the seat.
6. Cancelling adds one back to the same number. It has the same weakness: it reads the number, then writes it again.
7. Next, the ordinary tests the box office has now. They show what tests of one call at a time can check. With one
   seat left, the first customer gets it, the second doesn't, and none are left.
8. The second test cancels a seat, and it goes back on sale. [pause 600ms] Every call finishes before the next one
   starts, so the race never happens.
9. Here's a test that tries harder: it starts two threads itself. Each customer waits at a gate. Once it opens, the
   customer tries to reserve, and the test counts every seat sold.
10. Two customers start, and the test opens the gate, so both try to reserve the last seat together. It waits for both
    to finish.
11. Last, it checks that only one seat was sold. [pause 600ms] But the race needs one thread to run between the other's
    two steps, a window of a few nanoseconds. Whether that happens is up to the machine.
12. And this is the Lincheck test. A small JUnit extension, named at the top, keeps its report to one screen. The test
    starts the box office with one seat left.
13. It names two operations: reserve, and the seats left. There are no threads here, and no expected results.
    Lincheck calls the operations from two threads, in many orders.
14. The test itself is one line. Lincheck throws if any result couldn't come from one-at-a-time calls, and the test
    fails if it throws.
15. The settings choose model checking, which tries the interleavings step by step, and ten random mixes of calls. No
    calls are made before the threads start, so every mix begins from the box office the test made.
16. We run all the tests on today's box office. [pause 1s] The ordinary tests pass, and so does the test with two
    threads, as it does almost every run. [pause 600ms] Lincheck fails. Both customers got the last seat, which no
    one-at-a-time order allows. Then it prints the interleaving. Thread two checks, and finds one seat. Lincheck
    switches threads. Thread one reserves the seat. Thread two carries on, and takes another. The seats left are now
    minus one. [pause 600ms] It finds the same interleaving every run.
17. Here is the fixed box office. The seats left are an atomic integer. Reserving checks and takes a seat in one atomic
    step, so no other thread can run between the two.
18. A cancelled seat goes back in the same way, in one atomic step. [pause 600ms] We run the tests again. [pause 1s]
    Lincheck tries the same interleavings, and every result fits some one-at-a-time order. All the tests pass.
