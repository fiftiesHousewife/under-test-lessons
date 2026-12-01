# Narration: finding flaky tests

One item per scene of [finding-flaky-tests.scenes](finding-flaky-tests.scenes). The intro and closing slides have their
own narration, in [finding-flaky-tests.slides.md](finding-flaky-tests.slides.md). Written to be spoken.

1. Step one. Add Awaitility to the version catalogue.
2. Step two. Add it to the lesson. Only the tests need to wait, so it is a test dependency.
3. Here is the order desk's code. It hands the confirmation email to a background thread, and returns straight away.
4. The code under test is the mail server as it runs today, in busy, shared continuous integration. Most messages
   go at once. But every third one waits 600 milliseconds in a queue. The code is right. It is only slower some of the
   time.
5. Now, the sleeping test. Instead of the usual test annotation, it has JUnit's repeated test annotation, with a
   count of 5, so JUnit runs it 5 times and reports each run on its own. Each run places an order, numbered by the run.
6. Then the test sleeps for 200 milliseconds. The sleep is a guess at how long the confirmation takes. On the machine
   it was written on, the guess was always long enough.
7. After the sleep, it checks once that the confirmation has gone. There's no second look. If the mail server took
   longer than the guess, the run fails, though the code did nothing wrong.
8. The fix is to wait for the email, not for a fixed time. The waiting test runs 5 times too, and places the same
   order. With Awaitility, a library for tests that wait, it checks every 50 milliseconds, for at most 2 seconds. A
   longer sleep is no cure. It slows every run, and still fails on a slow enough day.
9. What it waits for is the result itself: the confirmation in the list of messages the mail server has sent. The
   moment it's there, the test goes on. Only after 2 seconds without it does the test fail.
10. We run both tests on today's busy machine. The sleeping test passes twice, fails on its third run, and then passes
    again. Nothing changed between the runs. That is a flaky test, and every flaky failure teaches people to rerun the
    build, and then to ignore real failures too. Run only once, it would have passed, and the team would have merged it. The waiting test
    passes all 5 runs.
11. Last, the same tests on a quiet machine, like the laptop we wrote them on. [pause 1s] Every run of both tests
    passes. That is how a sleeping test gets merged. So wait for the result, and let no new test in until it has passed
    5 runs in a row.
