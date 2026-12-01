# Narration: Temporary folders

One item per scene of [junit-temporary-folders.scenes](junit-temporary-folders.scenes). The intro and closing slides
have their own narration, in [junit-temporary-folders.slides.md](junit-temporary-folders.slides.md). Written to be
spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Temporary folders are part of it, so there
   is nothing more to add.
3. Here is the export, as the accounts system relies on it. It names the file, orders dot csv, and its header. Its
   one method takes the day's orders, and the folder to write into, so a test can choose where the file goes.
4. The code under test is today's export. It starts the file's lines with the header. Then, for each order, it
   adds a line.
5. When it meets a cancelled order, it should skip it and carry on. Instead, it returns. [pause 300ms] The method
   stops right there.
6. The line that writes the file comes last. So on any day with a cancelled order, the export writes no file at all.
   The accounts get nothing.
7. These are tests with a fixed folder, the way many old tests do it. Both tests write to the same folder under the
   build, and nothing ever cleans it up.
8. The first test exports 2 orders into that folder, and checks the file holds the header and both lines. It passes,
   and leaves the file there.
9. The second test puts a cancelled order between the two. Then it reads the orders file in the folder, whatever
   wrote it. On today's export, that's the file the first test left, and a leftover file looks just like the right
   answer. [pause 600ms] The bug is in the export. The shared folder is why this test passes anyway.
10. The same two tests now ask for a temporary folder. Each test marks a parameter, a path, with JUnit's temp dir
    annotation. Before the test, JUnit makes a new, empty folder and passes it in. After the test, JUnit deletes it.
11. Each test writes into its own folder, and reads only from it. So no test can read a file another one left behind,
    and tests with their own folders can safely run at the same time.
12. We run both sets of tests against today's export. With the fixed folder, both tests pass. The cancelled-order test
    read the file the first test wrote, so the missing file went unnoticed. With temporary folders, the test fails, and
    says no orders file was written.
13. Now the export that leaves cancelled orders out. It keeps only the orders that weren't cancelled, and turns each
    one into a line.
14. Then it always writes the file: the header first, then those lines. We run the same tests. [pause 1s] Every test
    passes.
