# Slides: Temporary folders

Sources: the JUnit user guide (built-in extensions: @TempDir creates and cleans up a temporary folder for a test or for
all tests in a class; its cleanup modes ALWAYS, the default, ON_SUCCESS and NEVER; annotations: @TempDir by field or
parameter injection), JUnit 5.4.0's release notes (a new @TempDir extension, formerly part of JUnit Pioneer, in
February 2019), and JUnit 4's release notes for version 4.7 (rules, such as TemporaryFolder).

## intro: Temporary folders
- The problem: one cancelled order, and no file at all
- The fix: a new, empty folder for every test
- The tool: JUnit
Picture: road
Say: In this lesson, we look at JUnit's temporary folders: a new, empty folder for every test that writes files. We'll
  see an end-of-day export that writes no file at all, and how a temporary folder lets the test check exactly what was
  written.

## intro: Our example: a shop's end-of-day export
- Every night, the day's orders are written to a file, orders.csv
- A header, then one line per order: cancelled orders are left out
- The accounts system reads that file
Picture: files
Say: Our example is a shop's end-of-day export. Every night, it writes the day's orders to a file. It has a header, then
  one line for each order, and cancelled orders are left out. The accounts system reads that file.

## intro: A leftover file
- Today's export writes no file on a day with a cancelled order
- The tests all write to one fixed folder, never cleaned up
- The cancelled-order test reads the file the test before it wrote
- So it passes, and the bug goes unnoticed
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] Today's export writes no file at all on a day with a cancelled order. The
  tests should catch that. But they all write to one fixed folder, and nothing cleans it up. So the cancelled-order
  test reads the file the test before it wrote. It passes, and the missing file goes unnoticed.

## intro: JUnit's temporary folders
- @TempDir marks a test's folder: a parameter, or a field
- Before the test, JUnit makes a new, empty folder
- After the test, JUnit deletes it
- Each test writes, and reads, only its own files
Picture: robot
Say: JUnit's temporary folders fix that. The temp dir annotation marks the folder a test needs. Before the test, JUnit
  makes a new, empty folder, and passes it in. After the test, JUnit deletes it. So each test writes, and reads, only
  its own files.

## intro: Tests with a fixed folder
- The export, inside the frame
- One fixed folder, outside it, shared by both tests
- The first test's file is still there for the second
Diagram: The fixed-folder tests
Say: Here's what the tests with a fixed folder cover. The export is inside the frame. The folder it writes into sits
  outside it, and both tests share it. Nothing cleans it up, so the second test can read the file the first one left.

## intro: Tests with a temporary folder
- The same export as the fixed-folder tests
- A new, empty folder for each test, not one shared folder
- No file left over, so a missing one shows
Picture: folders
Say: The tests with a temporary folder cover the same export. What changes is the folder it writes into. Each test gets
  a new, empty one, in place of one shared folder. So the only file in it is the one the export wrote. If the export
  writes none, the test finds none.

Include: how-we-build

## closing: When to use a temporary folder
- Whenever code under test reads or writes files: exports, imports, reports, caches
- In old tests, look for fixed paths and the system's temp folder with a fixed name
- Pass the folder into the code, so the test can choose it
Picture: map
Say: When should you use a temporary folder? [pause 1600ms] Whenever the code under test reads or writes files, such as
  exports, imports, reports and caches. In old tests, look for fixed paths, and for the system's temp folder used with a
  fixed name. And pass the folder into the code, so a test can choose where it writes.

## closing: Where it came from
- JUnit 4.7 added rules, among them TemporaryFolder
- @TempDir came to JUnit 5.4, in 2019, from JUnit Pioneer
- JUnit 6 is the current generation
Picture: book
Say: JUnit 4 point 7 added rules, among them the temporary folder rule. The temp dir annotation came to JUnit 5 point 4,
  in 2019, from JUnit Pioneer, a project of extra JUnit extensions. JUnit 6 is the current generation.

## closing: Find out more
- https://docs.junit.org/current/writing-tests/built-in-extensions.html — JUnit's user guide on @TempDir
- https://junit.org — JUnit
- {lessons-repo}/tree/main/lessons/junit-temporary-folders — run this lesson yourself: its test code and examples
- Exercise: export a day when every order was cancelled; the README has the steps and the answer
Picture: globe
Say: To find out more, read the JUnit user guide's section on its built-in extensions, which covers temporary folders.
  The links on screen also take you to this lesson's test code and examples, to run yourself. And try the exercise in
  the README: export a day when every order was cancelled, in a folder of its own, and expect just the header.
