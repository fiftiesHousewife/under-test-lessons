# Narration: concurrency tests

One item per scene of [concurrency-tests.scenes](concurrency-tests.scenes). The intro and closing slides have their
own narration, in [concurrency-tests.slides.md](concurrency-tests.slides.md). Written to be spoken.

1. Step one. Add Lincheck to the version catalogue.
2. Step two. Add it to the lesson, as a test dependency: only the tests need it.
3. Step three, for machines that are locked down. Lincheck changes the code under test as it loads, so it can switch
   threads between its steps. To do that, it attaches an agent to the running test. Many company machines refuse
   that. So the tests start with the agent already in place, from the Byte Buddy jar that Lincheck brings with it.
4. Let's start with the code under test, so we know what each thread does. This is today's box office. [pause 600ms]
   The seats left are a plain number, shared by every thread. [pause 600ms] Reserving a seat takes two steps. First,
   it checks there's a seat left. Then it takes one away, and says yes. [pause 600ms] Cancelling adds one back. Each
   of these steps is safe on its own. The danger is another thread running between them.
5. Next, the ordinary tests the box office has now. They show what tests of one call at a time can check. [pause 600ms]
   With one seat left, the first customer gets it, the second doesn't, and none are left. A cancelled seat goes back
   on sale. [pause 600ms] Every call finishes before the next one starts, so the race never happens.
6. Here's a test that tries harder: it starts two threads itself. Both customers wait at a gate. The test opens it, and
   both try to reserve the last seat together. [pause 600ms] It checks that only one seat was sold. But the race needs
   one thread to run between the other's two steps, a window of a few nanoseconds. Whether that happens is up to the
   machine.
7. And this is the Lincheck test. It starts the box office with one seat left. [pause 600ms] It names two operations:
   reserve, and the seats left. There are no threads here, and no expected results. [pause 600ms] Lincheck throws if
   any result couldn't come from one-at-a-time calls. A small JUnit extension, named at the top, keeps its report to
   one screen.
8. The settings choose model checking, which tries the interleavings step by step, and ten random mixes of calls. Every
   mix starts with the seat still for sale.
9. We run all the tests on today's box office. [pause 1s] The ordinary tests pass, and so does the test with two
   threads, as it does almost every run. [pause 600ms] Lincheck fails. Both customers got the last seat, which no
   one-at-a-time order allows. Then it prints the interleaving. Thread two checks, and finds one seat. Lincheck
   switches threads. Thread one reserves the seat. Thread two carries on, and takes another. The seats left are now
   minus one. [pause 600ms] It finds the same interleaving every run.
10. Here is the fixed box office. The seats left are an atomic integer. Reserving checks and takes a seat in one atomic
   step, so no other thread can run between the two. Cancelling adds one in the same way. [pause 600ms] We run the
   tests again. [pause 1s] Lincheck tries the same interleavings, and every result fits some one-at-a-time order. All
   the tests pass.
