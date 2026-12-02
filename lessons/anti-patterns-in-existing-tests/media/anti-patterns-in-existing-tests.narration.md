# Narration: anti-patterns in existing tests

One item per scene of [anti-patterns-in-existing-tests.scenes](anti-patterns-in-existing-tests.scenes). The intro and
closing slides have their own narration, in
[anti-patterns-in-existing-tests.slides.md](anti-patterns-in-existing-tests.slides.md). Written to be spoken.

1. Step one. ArchUnit is already in the version catalogue, from the lesson on architecture rules, and so is Mockito.
   Both come from the binary repository you use: Maven Central, or your company's own, such as Artifactory or Nexus.
2. Step two. The lesson's tests use ArchUnit to read the old tests. They get Mockito too, but only for the names of its
   annotations and methods, which the checks look for.
3. Step three. The old online shop gets a source set of its own, its code and its old tests, as they came to us. We
   compile its tests, but never run or change them here. The checks read their compiled classes from the test class
   path. And the last lines switch off the code-quality checks for the shop, since it is the lesson's subject, not our
   code.
4. Step four. The build hands the tests the register's path, as a system property. With today's code, it hands them an
   empty one, since there's no register yet. Below, the tests read that property. With no path, they start from an
   empty register.
5. Step five. This task prints the findings as a table, each with its decision from the register. It reads the report
   the first check writes. Gradle runs it after every test run, so the table follows the tests' results.
6. The shop has 13 old tests, and coverage counts every one. Here are 3 of them. The empty basket test checks nothing.
   The gift card test was switched off when it started failing, and stayed off. And the place order test checks only
   that an order came back, whatever is in it.
7. These tests wait. Each sends an order to the warehouse in the background, then sleeps, for half a second or a whole
   second, and hopes the work is done. On a busy continuous integration server, the work may not have
   finished yet. And the order number
   tests share one counter, so they only pass in the order the annotation sets.
8. This test class mocks everything. A mock is a stand-in that records how it was called. Five of them here, one for
   each thing the checkout uses, so its tests check the calls the code makes, and little of what it does.
9. Now for the checks. Each kind of anti-pattern is one ArchUnit rule about a test, one to a line. Is it disabled?
   Does its class have five or more mock fields? Does it make no real assertion? Does its class fix the order its
   tests run in? And does it sleep, in the test or in its set-up?
10. So what counts as a real assertion? A call to AssertJ, to JUnit's assertions, or to Mockito's verify. The short
    list above takes out the calls that only check an answer exists. They pass whatever the code does, so a test that
    makes only those has no real assertion.
11. At the bottom, the mock rule counts the fields marked with Mockito's mock annotation. The checkout's old test class
    has five of them, so each of its tests counts as mocking everything. A class that makes its mocks by calling
    Mockito's mock method gets past this rule. The exercise at the end closes that gap.
12. Next, two tests use the rules. At the top, ArchUnit imports the compiled classes of the old shop's tests, and picks
    out every test among them. No test runs. Then the rules turn those tests into findings. And the test reads in the register the
    build names.
13. The first test lists every finding, with its test, file and line, and writes them to a report for triage. Its one
    check is that each rule found at least one test. So it never fails on an old anti-pattern.
14. The second test is the ratchet, which turns one way only. It compares the findings with the register. It fails on
    any finding missing from the register. And it fails on any row whose finding has gone, so the register stays
    true.
15. We run the checks with no register yet. [pause 1s] The list names 9 anti-patterns in 8 of the 13 tests, each with
    its file and line. None is in the register, so the ratchet fails, and says 9 are missing. The first step is to
    write them down.
16. Here is the register, written down after triage. One row for each finding, with its decision. The disabled test goes
    to the shop's owner. We fix the tests that wait or depend on order with the flaky tests, strengthen the rest, and
    delete none.
17. We run the same checks with the register. [pause 1s] All 5 tests pass. Every finding has its decision beside it, and
    a new anti-pattern would now fail the build.
