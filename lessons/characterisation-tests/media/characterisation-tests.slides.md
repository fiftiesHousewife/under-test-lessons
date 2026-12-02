# Slides: characterisation tests

Sources: approvaltests.com and the ApprovalTests Java repository (how approvals work: a snapshot of the result, an
approved file and a received file); Michael Feathers, Working Effectively with Legacy Code (2004), which named
characterisation tests.

## intro: Characterisation tests
- A developer tidies up an old statement printer
- The rewrite moves a closing balance by 25 pounds
- The old test still passes
Picture: road
Say: The next stop on the journey is characterisation tests: tests that record what old code does today, right or wrong,
  so any change is noticed. We'll write one with a library called ApprovalTests. [pause 600ms] Here is the problem. A
  developer tidies up a bank's old statement printer. The rewrite quietly moves a customer's closing balance by 25
  pounds. And the old test still passes.

## intro: Our example: a bank statement printer
- Prints a month of transactions with a running balance
- Charges a £25 overdraft fee when the balance goes too low, even at exactly zero
- Prints the interest earned when the closing balance is over £1,000
Picture: statement
Say: Our example is a bank's statement printer. It prints a month of transactions with a running balance. It charges a
  25 pound overdraft fee when the balance goes too low, and it turns out that includes a balance of exactly zero. And it
  prints the interest earned when the balance ends the month over 1000 pounds. Its rules are written down only in its
  code.

## intro: Why the old test misses the change
- Its one test checks only that a statement came back
- The rewrite charges no fee at exactly zero
- Every balance after that moves by 25 pounds
Picture: magnifier
Say: So why does the old test miss the change? [pause 1600ms] The printer's one test prints a short statement, and
  checks only that a closing balance line came back. The rewrite stops charging the fee at a balance of exactly zero.
  Every balance after that moves by 25 pounds. And the old test still passes.

## intro: What the weak test covers
- The printer is inside the frame
- Two transactions, typed into the test
- It checks only that one line is there
Diagram: The weak test
Say: Here's the old test, a weak test. The printer is inside its frame, and every line of the printer runs. But the
  test checks only that a closing balance line is there. Any amounts would pass.

## intro: The fix: record what it does today
- Run a month that reaches every rule
- Keep the whole statement it prints
- Any later change to it fails the test
- A person decides: a fix, or a bug
Picture: camera
Say: The answer is characterisation tests. A characterisation test records what the code does today, right or wrong.
  It runs a month that reaches every rule, and keeps the whole statement. Any later change to that statement fails the
  test. Then a person decides whether the change is a fix, or a bug.

## intro: ApprovalTests
- A library that compares a whole output with an approved file
- The first run writes a received file
- A person checks it, and approves it
- A later run that differs fails
Picture: files
Say: ApprovalTests is a library that compares a test's whole output with a saved copy, the approved file. On the first
  run, it writes the output to a received file. A person checks it, and approves it by renaming it. After that, a run
  whose output differs fails, and leaves a new received file beside the approved one.

## intro: What the characterisation test covers
- The same printer, inside the frame
- A month that reaches every rule
- Every line compared with the approved file
Picture: files
Say: Now the characterisation test. Its frame is the same as the weak test's: the printer. Only the check differs. The test prints a month that reaches every
  rule, and ApprovalTests compares every line with the approved file. So a change to any amount, fee or balance fails
  the test.

Include: how-we-build

## closing: When to use characterisation tests
- In discovery, and before changing code you can't fully explain
- On outputs that are files, reports, messages or long text
- A difference is a question, not automatically a bug: approve it, or fix the code
Picture: map
Say: When should you use characterisation tests? [pause 1600ms] Before you change code you can't fully explain, and
  wherever the output is a file, a report, or a message. When a test fails, treat the difference as a question. If the
  change is intended, approve the new output. If not, fix the code. Then use mutation testing to see how much the tests
  really catch.

## closing: Where they came from
- Michael Feathers named characterisation tests in Working Effectively with Legacy Code, in 2004
- ApprovalTests is associated with Llewellyn Falco, with libraries for many languages
- The same idea is also called golden master or snapshot testing
Picture: book
Say: Michael Feathers named characterisation tests in his 2004 book, Working Effectively with Legacy Code. ApprovalTests
  is closely associated with Llewellyn Falco, and has libraries for many languages. You may also hear the same idea
  called golden master testing, or snapshot testing.

## closing: Find out more
- https://approvaltests.com — ApprovalTests' website
- https://github.com/approvals/ApprovalTests.Java — the Java library and its documentation
- {lessons-repo}/tree/main/lessons/characterisation-tests — run this lesson yourself: its test code and examples
- Exercise: approve a small statement that pins down the fee at exactly zero; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the ApprovalTests website and its Java library. The links on screen also take you to
  this lesson's test code and examples, so you can run them yourself. And try the exercise in the README: approve a
  small statement that pins down the fee at exactly zero, and see how small the change is.
