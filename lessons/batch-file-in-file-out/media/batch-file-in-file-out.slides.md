# Slides: batch file-in, file-out

Sources: the JUnit user guide (temporary folders with @TempDir, part of JUnit Jupiter since JUnit 5.4 in 2019);
docs.spring.io/spring-batch/reference (a job is made of steps; a chunk-oriented step reads items one at a time with an
ItemReader, hands each to an ItemProcessor, and writes them a chunk at a time with an ItemWriter, committing a
transaction for each chunk; spring-batch-test: @SpringBatchTest puts JobOperatorTestUtils in the test's Spring context,
and its startJob method runs a whole job, end to end); Maven Central (org.springframework.batch:spring-batch-core and
spring-batch-test 6.1.0, built on Spring Framework 7.1); datafaker.net and github.com/datafaker-net/datafaker (Apache
2.0 licence; a modern fork of java-faker; more than 250 data providers; a seed, as in new Faker(new Random(0)), gives
repeatable results; Java 17 or later); RFC 2104 (HMAC, a keyed hash, February 1997); Java Security Standard Algorithm
Names (HmacSHA256).

## intro: Every piece passes, the file fails
- The nightly settlement file loses its closing line
- So the bank rejects the file
- Every test of the pieces still passes
Picture: statement
Say: Let's look at file-in, file-out tests of a batch job, with Spring Batch's test library, JUnit and Datafaker.
  [pause 600ms] They catch bugs like this one. Each night, a job writes a settlement file for the bank. Today, the file
  loses its closing line, so the bank rejects it. Yet every test of the pieces passes.

## intro: Our example: a nightly settlement file
- Each night, a job reads the day's payments
- It writes a settlement file for the bank
- A header, a line per payment, and a closing line
- The closing line gives the count and the total
Picture: files
Say: Our example is a nightly job that settles the day's payments with the bank. It reads the payments from a file: an
  account number and an amount in pence for each. It writes a settlement file for the bank to collect. The file starts
  with a header, then a line for each payment, in pounds. Last comes the closing line, with the number of payments and
  their total. The bank checks those two numbers against the lines above, and rejects a file it can't check.

## intro: What a batch job is
- A program that works through records in bulk
- It runs on a schedule, with no user waiting
- Most read a file, and write another
Picture: queue
Say: So what is a batch job? [pause 1600ms] It's a program that works through a large number of records in one go. It
  runs on a schedule, often at night, with no user waiting for an answer. Most read a file, or a table, and write
  another for the next system to read. Banks, payroll and billing all run on batch jobs.

## intro: How Spring Batch runs a job
- A reader takes one record at a time
- A processor turns it into what to write
- A writer writes them, a chunk at a time
- Our job's chunks hold 100 payments
Picture: layers
Say: Spring Batch is a framework for writing batch jobs in Java. [pause 600ms] A job is made of steps, and ours has just
  one. In each step, a reader takes one record at a time from the input. A processor turns each record into what the
  step writes. And a writer writes the results, a chunk at a time. A chunk is a group of records handled together, and
  Spring Batch saves its progress after each one. Our job's chunks hold 100 payments.

## intro: Why the bank rejects the file
- Today's writer writes the header and the payment lines
- Then it stops, with no closing line
- The reader and the processor are right
- The tests of the pieces never run the writer
Picture: magnifier
Say: Why does the bank reject the file? [pause 1600ms] Today's writer writes the header, and a line for each payment.
  Then it stops. There's no closing line, so the bank has no count or total to check. The reader and the processor do
  their work right. And the tests of the pieces never run the writer.

## intro: What the pieces' tests cover
- One line, written in the test
- Read, processed, and checked as text
- The writer and the files stay outside
Diagram: The pieces' tests
Say: Compare the tests we have. Each one starts from a single line, written in the test. It reads the line, processes
  it, and checks the text it becomes. The writer and both files are outside the frame. So the missing closing line
  can't make these tests fail.

## intro: What the whole-job test covers
- The real job, run by Spring Batch
- A real payments file, in a fresh folder
- The settlement file the job really writes
Diagram: The whole-job test
Say: That's where a whole-job test comes in, from file in to file out. Spring Batch runs the real job, on a real
  payments file, in a folder of the test's own. Then the test reads the settlement file the job wrote. Now the writer is
  inside the frame, missing closing line and all. So this test can fail when the file is wrong.

## intro: Where test input comes from
- A whole-job test needs a whole input file
- Real files hold personal data, such as account numbers
- Real customer data is never kept with the tests
- So we make it up, or mask a real day
Picture: folders
Say: The next question is where a whole input file comes from. [pause 600ms] Copying last night's real file is
  tempting. But real files hold personal data, such as account numbers. Everything kept with the tests is copied to
  every developer's machine, and to every build. So real customer data is never kept there. That leaves two ways. Make
  the data up, or take a day of real data and mask it first.

## intro: Datafaker
- A library that makes up realistic test data
- Names, addresses, account numbers: never real
- The same data every run, from a seed
Picture: dice
Say: Datafaker is a library that makes up realistic test data. It has more than 250 kinds, from names and addresses to
  account numbers. The values look real, but belong to no real person. Give it a seed, a starting number for its random
  choices, and it makes the same data on every run. So a test that fails today fails the same way tomorrow. That's why
  the lesson uses it: a whole day of payments, with no real customer in it.

## intro: Masking a day of real data
- Made-up data can miss what real days hold
- So we also keep one real day, masked first
- Each account number becomes a keyed substitute
- lesson: Masking captured data so tests still work (masking-captured-data)
Picture: twins
Say: Made-up data can miss what real days hold. So the second test uses one real day, masked before we kept it. Data
  masking replaces the personal data in a copy of real data. Here, each account number becomes a keyed substitute. It's
  made with HMAC, a standard way to mix a value with a secret key. The same number always gets the same substitute, so
  each payment still matches its line in the bank's file. Without the key, there's no way back to the number. The
  lesson on masking captured data goes further.

## intro: Reading the output back as records
- The test reads the file as the bank would
- A header, the payment records, a closing record
- It compares them field by field
- A failure names the field, and both values
Picture: table
Say: Once the job has run, the test reads its file back the way the bank would. Not as lines of text, but as records:
  the header, one record for each payment, and the closing record. Then it compares each record with the one expected,
  field by field. So a failure names the field that's wrong, and shows both values.

## intro: When to use whole-job tests
- For every batch job whose files other systems read
- Beside the pieces' tests, never in place of them
- On every pull request: a small file runs in seconds
Picture: map
Say: When should you write whole-job tests? [pause 1600ms] For every batch job whose files other systems read. Keep them
  beside the tests of the pieces, never in place of them. The pieces' tests pin down each rule, and the whole-job test
  checks the file. And run them on every pull request. With a small input file, the whole job runs in seconds.

## intro: What we'll do in the code
- Add Spring Batch and Datafaker to the build
- Look at the job, today's writer and the pieces' tests
- Make up a day's payments, run the whole job, read the file
- Run the tests on today's code and on the fix
Picture: terminal
Say: Here's the plan for the code. We add Spring Batch and Datafaker to the build. We look at the job, today's writer,
  and the tests of the pieces. Then we make up a day's payments, run the whole job, and read its file back as records.
  We try a masked day of real data too. Finally, we run the tests on today's code and on the fix.

Include: how-we-build

## closing: Where the tools came from
- JUnit has made temporary folders since JUnit 5.4, in 2019
- Spring Batch has its own test library, for jobs written with it
- Datafaker is a modern fork of an older library, Java Faker
- The keyed hash, HMAC, was described in RFC 2104, in 1997
Picture: book
Say: JUnit has made temporary folders for tests since version five point four, in 2019. Spring Batch has its own test
  library, for jobs written with it. Datafaker is a modern fork of an older library, Java Faker. And the keyed hash
  behind the substitutes was described in an internet document in nineteen ninety-seven.

## closing: Find out more
- https://docs.spring.io/spring-batch/reference/testing.html — testing Spring Batch jobs
- https://www.datafaker.net — Datafaker, and its guide to repeatable results
- https://junit.org — JUnit, with its user guide on temporary folders
- {lessons-repo}/tree/main/lessons/batch-file-in-file-out — run this lesson yourself: its test code and examples
- Exercise: run the job on 250 payments, 3 chunks, and check every payment is in the file; the README has the steps and the answer
Picture: globe
Say: To find out more, read the Spring Batch guide to testing jobs, Datafaker's guide, and the JUnit user guide on
  temporary folders. The links on screen also take you to this lesson's test code and examples, to run yourself. And try
  the exercise in the README: run the whole job on 250 payments, enough for 3 chunks, and check that every payment is in
  the file.
