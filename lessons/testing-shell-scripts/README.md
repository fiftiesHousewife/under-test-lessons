# Testing shell scripts

**Run a shell script from a JUnit test, with stand-in commands first on its PATH, and check what it leaves behind.**

Shell scripts do real work: they move files, call `curl`, `scp` or a database's command-line tool, and delete what they
think is finished with. They are rarely tested, because the programs they call reach real systems. A script finds each
program by name, in the folders its PATH lists, in order. So a test can put a folder of small stand-in commands first
on that PATH: each notes how it was called, and answers as the test says, working or failing on demand. The test runs
the script with bash and checks the files it leaves, what it prints and its exit code. It needs nothing beyond JUnit;
on Windows the tests use the bash that Git for Windows installs.

## Run the example

```bash
./gradlew :lessons:testing-shell-scripts:test -Pcode=today   # today's script: a failed upload deletes the orders, and it ends well
./gradlew :lessons:testing-shell-scripts:test                # the fixed script: the orders are kept until the upload works
```

The example is a shop's nightly job: compress the day's orders, upload them to the archive with `curl`, delete the
local copies.

- [Today's `archive-orders.sh`](example/src/main/scripts/today/archive-orders.sh) deletes the orders whether or not
  the upload worked, and ends well either way.
- [`ArchiveOrdersWeakTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/scripts/ArchiveOrdersWeakTest.java)
  is the "before": a stand-in `curl` that always works, so it passes, and never asks about a failed upload.
- [`ArchiveOrdersTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/scripts/ArchiveOrdersTest.java)
  is the "after": a stand-in `curl` that fails as the real one does when the archive can't be reached, and checks that
  the orders are still there and the script ends in an error.
- [`StandIns`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/scripts/StandIns.java) writes the
  stand-in commands, and [`ScriptRunner`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/scripts/ScriptRunner.java)
  runs the script with them first on its PATH.

## Exercise

The archive's name holds the day's date. Is it the right date, in the right order?

1. Beside [`ArchiveOrdersTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/scripts/ArchiveOrdersTest.java),
   add a test with a stand-in `date` as well as `curl`, which answers as `date` would on one day you choose, using
   `StandIns.script`.
2. Check the address the stand-in `curl` was given ends with the archive's name for that day, year, month, then day.
3. Compare with the answer, [`ArchiveNameAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/scripts/answer/ArchiveNameAnswerTest.java),
   which runs against today's script with:

```bash
./gradlew :lessons:testing-shell-scripts:test -Pcode=answer   # today's script swaps the day and month in the archive's name: 1 test fails
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/testing-shell-scripts.html) (its source is [`media/testing-shell-scripts.deck.html`](media/testing-shell-scripts.deck.html)). Arrow keys
  move between slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **For scripts that call other programs:** `curl`, `scp`, `sendmail`, a database's or a vendor's command-line tool,
  anything slow, needing passwords, or able to reach production.
- **Make each stand-in fail as the real program does,** with its exit code and its message, and test what the script
  does next.
- **Scripts must call programs by name,** not by a fixed path such as `/usr/bin/curl`, or no stand-in can take their
  place.
- **Not when the script's work is all in the program it calls:** test that program instead.
- **A stand-in only answers as you think the real program does:** now and then, check the real program still answers
  that way.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |

AssertJ runs on Java 8 as it is. On Java 8, write the stand-ins' text with `Files.write` instead of
`Files.writeString`, and the answer's stand-in `date` as joined strings instead of a text block.

## Find out more

- [The Bash manual](https://www.gnu.org/software/bash/manual/bash.html), on how commands are found through PATH, and on
  `set -e` and exit codes
- [`ProcessBuilder`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ProcessBuilder.html), which
  starts the script with its own PATH
- [JUnit's temporary folders](https://docs.junit.org/current/user-guide/#writing-tests-built-in-extensions-TempDirectory),
  where each test's files and stand-ins live
- [ShellCheck](https://www.shellcheck.net/), which finds common mistakes in a script before it runs; it isn't on Maven
  Central, so this lesson leaves it out
- The toolkit's rule for [stand-in commands](https://github.com/fiftiesHousewife/under-test/tree/main/techniques/stand-in-commands)
