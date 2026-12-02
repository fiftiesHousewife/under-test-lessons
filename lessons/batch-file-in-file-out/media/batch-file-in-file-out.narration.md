# Narration: batch file-in, file-out

One item per scene of [batch-file-in-file-out.scenes](batch-file-in-file-out.scenes). The intro and closing slides have
their own narration, in [batch-file-in-file-out.slides.md](batch-file-in-file-out.slides.md). Written to be spoken.

1. Step one, the version catalogue. Spring Batch has one version, shared by two libraries: the framework itself, and
   its test library. Datafaker has a version and an entry of its own.
2. Step two, the lesson's build file. The job itself needs only Spring Batch. Spring Batch's test library and
   Datafaker are test dependencies, so they never ship with the job.
3. Let's start with the job, and its one step, to see the three parts the tests treat so differently. The step works
   through the payments in chunks of 100. [pause 600ms] Each payment goes through the reader, then the processor, then
   the writer. The processor is a single method, which turns a payment into its settlement line. The writer comes from
   each version of the job: today's, or the fix.
4. Next, the reader and the processor. The reader opens the payments file named when the job starts, and reads it one
   line at a time. [pause 600ms] Each line becomes a payment: an account number, and an amount in pence.
   [pause 600ms] Below, the processor turns the pence into pounds, with two decimal places. And each settlement line
   knows its own text: PAY, the account, and the amount.
5. Here is today's writer, where the bug is. It writes the header, then the text of each settlement line, one to a
   line. [pause 600ms] And that's all. Nothing comes after the payment lines, so the bank has no closing line to
   check. There's a second weakness here, for the exercise at the end: watch what happens when a day has more than one
   chunk of payments.
6. These are the tests of the pieces, the ones the job has today. The test starts from one line, written in the test
   itself. It reads that line into a payment. It never opens a file.
7. Then it checks the payment, and the settlement line it becomes, as text. A second payment checks the pounds again.
   [pause 600ms] They pass, because each piece is right. None of them runs the writer, or looks at a whole file.
8. A test of the whole job needs a whole input file, and Datafaker makes one up. [pause 600ms] It starts from a fixed
   seed, 42, so it makes the same payments on every run. [pause 600ms] Each payment gets an 8-digit account number,
   and an amount of up to 2500 pounds. [pause 600ms] Then the payments go into the job's input file, one line each.
9. Now the whole-job test, starting with its set-up. Spring Batch's test annotation gives the test a helper that
   starts the real job. The Spring configuration picks which job: today's, or the fix. [pause 600ms] The helper
   arrives in the field below. [pause 600ms] Then JUnit's temporary folder annotation gives each test a fresh folder,
   and deletes it afterwards. So one run never leaves files behind for the next.
10. With the set-up in place, the first test asks Datafaker for 12 payments, and writes them into the test's folder.
    [pause 600ms] Then it runs the job on that file. Last, it reads the settlement file back, and compares it with what
    the bank expects for the same payments.
11. Running the job takes a small helper. The job's parameters, the settings a job starts with, name the payments file
    and the settlement file, both in the folder. The helper starts the job, and the job must complete.
12. After the run, the test reads the settlement file back as records. It reads every line, and splits each one at its
    commas. Then it picks out the first line and the last.
13. The first line must be the header. Every line that starts with PAY becomes a payment record, with its account and
    amount.
14. And the last line must be the closing line, with its count and total. A closing line that's missing, or out of
    place, reads as empty, so the check names it. A missing header reads as empty too.
15. What does the bank expect? The test works it out from the same payments. Each one in pounds, in order. [pause 600ms]
    Then their count, and their total.
16. The checks compare three things, field by field: the header, the payment records in order, and the closing line.
    Each check has a name, so a failure says which one is wrong.
17. Our second test uses a day of real data, masked before we kept it. This is the code that masked it. It sets up
    HMAC, the keyed hash that comes with Java, with a fixed test key. [pause 600ms] Each account number becomes a
    keyed substitute: TEST, then twelve characters from the hash of the number and the key. [pause 600ms] Below, the
    masked payments. The first and third share a substitute, because they came from the same real account. In real
    use, keep the key apart from the tests.
18. This test runs the job on the masked payments. It compares the result with the settlement file the bank
    accepted that day, masked the same way. [pause 600ms] Each number has one substitute, so every payment still
    matches its line. And the closing line holds the bank's count and total: 6 payments, and 427 pounds 14.
19. We run the tests against today's job. The tests of the pieces pass. Both whole-job tests fail, on the same check.
    For the masked day, the closing line should give 6 payments, and 427 pounds 14. Today there is no closing line at
    all. The bank would reject the file.
20. Now for the fix. The fixed writer joins two writers. The first writes the same file, and asks the second for its
    closing line. The second keeps the totals.
21. The totals do the counting. For each line written, they add 1 to the count, and the line's amount to the total.
22. At the end of the file, they write the closing line from the count and the total. We run the same tests. [pause 1s]
    Every record matches: the header, each payment, and the closing line.
