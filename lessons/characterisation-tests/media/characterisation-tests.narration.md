# Narration: characterisation tests

One item per scene of [characterisation-tests.scenes](characterisation-tests.scenes). The intro and closing slides have
their own narration, in [characterisation-tests.slides.md](characterisation-tests.slides.md). Written to be spoken.

1. Step one. Add ApprovalTests to the version catalogue.
2. Step two. Add it as a test dependency of the lesson. There is nothing to configure.
3. Step three. When an approval fails, the test's message names only the two files. So the build has a task, the
   approval summary, that prints how the received file differs from the approved one, line by line. Gradle runs it
   after every test run.
4. Here is the code under test, the printer's loop, which has run for years without a real test. Each transaction moves
   the running balance. Then it prints a line: the date, the description, the amount, and the new balance.
5. The highlighted rule charges the 25 pound fee when a payment takes the balance to zero or below. Zero itself counts.
   The fee goes on a line of its own, and comes off the balance.
6. After the loop, a closing balance over 1000 prints the interest it earned, but the printer never adds it to the
   balance. Last comes the closing balance line.
7. Next, a weak test, the kind old code often has. It prints a short statement: a salary in, and the same amount out for
   the rent. That leaves the balance at exactly zero, so the printer charges the fee.
8. Then it checks only that a statement came back, with a closing balance line. It never checks the fee, or any amount.
   It would pass whatever the amounts were.
9. The characterisation test starts from a month that reaches every rule. The rent takes the balance to exactly zero.
   The groceries take it into overdraft. And the bonus lifts it high enough to earn interest.
10. One line hands the whole statement to ApprovalTests. On the first run, ApprovalTests writes it to a received file.
    Once we've checked it, we rename it to the approved file, which sits beside the test.
11. We run the tests against the old printer. Every test passes, and the approval summary says the statement matches
    its approved file.
12. Look at the approved statement. After the rent, the balance is exactly zero, and the printer charges an overdraft
    fee. The bank had forgotten that quirk. Now the test pins it down.
13. Now a tidier rewrite of the printer. The names are longer, and each line prints through one small helper. It reads
    better, and the weak test would still pass.
14. The fee rule has changed, though. It now says below zero, not zero or below. So a payment that leaves exactly zero
    no longer charges the fee.
15. We run the characterisation test against the rewrite. [pause 1s] It fails, and the approval summary shows each line
    that changed, approved and received. The fee at zero has gone, and the closing balance moved from 2030 pounds to
    2055. Is that a fix or a bug? That is a question for the application owner.
