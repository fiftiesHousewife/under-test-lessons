# Narration: characterisation tests

One item per scene of [characterisation-tests.scenes](characterisation-tests.scenes). The intro and closing slides have
their own narration, in [characterisation-tests.slides.md](characterisation-tests.slides.md). Written to be spoken.

1. Step one. Add ApprovalTests to the version catalogue.
2. Step two. Add it as a test dependency of the lesson. There is nothing to configure.
3. Step three. When an approval fails, the test's message names only the two files. So the build has a task, the
   approval summary, that prints how the received file differs from the approved one, line by line. Gradle runs it
   after every test run.
4. Here is the printer's loop, which has run for years without a real test. Each transaction moves the running
   balance and prints a line. The highlighted rule charges the 25 pound fee when a payment takes the balance to zero or
   below. After the loop, interest goes on a closing balance over 1000.
5. Next, a weak test, the kind old code often has. It prints a short statement, then checks only that a statement came
   back with a closing balance line. It would pass whatever the amounts were.
6. The characterisation test prints a month that reaches every rule: a balance of exactly zero, an overdraft, and
   interest. One line hands the whole statement to ApprovalTests. On the first run, ApprovalTests writes it to a
   received file. Once we've checked it, we rename it to the approved file, which sits beside the test.
7. We run the tests against the old printer. Every test passes, and the approval summary says the statement matches
   its approved file.
8. Look at the approved statement. After the rent, the balance is exactly zero, and the printer charges an overdraft
   fee. The bank had forgotten that quirk. Now the test pins it down.
9. Here is a tidier rewrite of the printer. It reads better, and the weak test would still pass. But its fee rule now
   says below zero, not zero or below.
10. We run the characterisation test against the rewrite. [pause 1s] It fails, and the approval summary shows each line
    that changed, approved and received. The fee at zero has gone, and the closing balance moved from 2030 pounds to
    2055. Is that a fix or a bug? That is a question for the application owner.
