# Slides: Anti-patterns in existing tests

Sources: ArchUnit's user guide (it reads compiled classes; frozen rules
record today's violations in a store and fail only on new ones); Maven Central (ArchUnit 0.4.0, April 2017); PMD's
documentation (CPD, the copy-paste detector, with a minimum number of tokens; 75 in this repository's build); van
Deursen, Moonen, van den Bergh and Kok, Refactoring Test Code, XP2001, Cagliari, May 2001 (a catalogue of test
smells); Gerard Meszaros, xUnit Test Patterns: Refactoring Test Code, Addison-Wesley, 2007; this lesson's runs.

## intro: Anti-patterns in existing tests
- An old shop has 13 tests
- Its coverage figure counts every one
- 8 of them have a habit that hides bugs
Picture: road
Say: In this lesson, we look at the tests you already have, and the habits that make them look stronger than they are.
  We'll find them with ArchUnit, write each one down, and make the build refuse new ones. [pause 600ms] Here is the
  problem. An old online shop has 13 tests, and its coverage figure counts every one. Yet 8 of them have a habit that
  hides bugs.

## intro: Our example: an old online shop
- Its basket takes 5% off orders of £50 or more
- It refunds orders to a card or a gift card
- It numbers orders, and sends paid ones to the warehouse
- Its checkout reserves stock, adds VAT, takes payment and sends a receipt
- Each part has old tests, which we keep as they are
Picture: basket
Say: Our example is an old online shop. Its basket takes 5 percent off orders of 50 pounds or more. It refunds orders,
  numbers them, and sends paid ones to the warehouse. Its checkout reserves the stock, adds VAT, takes the payment and
  sends the receipt. Each part has its old tests, which we won't change.

## intro: Why the tests look better than they are
- Some check nothing, or only that an answer exists
- A developer switched one off, and it stayed off
- Some sleep, or pass only in a set order
- One test class mocks everything it uses
Picture: magnifier
Say: So why do the old tests look better than they are? [pause 1600ms] Coverage counts the lines a test runs, not what
  it checks. One old test checks nothing at all, and another checks only that an answer exists. A developer switched
  one off when it started failing, and it stayed off. Some sleep, and hope the work is done. Some pass only in a set
  order. And one test class mocks everything the checkout uses. Habits like these are called anti-patterns, or test smells.

## intro: What the coverage figure counts
- The coverage report runs the old tests
- It counts every line of the shop they reach
- It never asks what a test checks
Diagram: The coverage figure
Say: Here's what the coverage figure measures. The report runs the old tests, and the shop is inside its frame. It
  counts every line of the shop the tests reach. It never asks whether a test checked anything useful. So 8 tests with
  a habit that hides bugs still count in full.

## intro: The fix: a register and a ratchet
- Find each anti-pattern, with its test, file and line
- Write it down in a register, with a decision
- A ratchet test refuses any new one
- Delete no old test yet
Picture: checklist
Say: The fix deletes no old test. Some of them pin down behaviour that nothing else records. Instead, we find each
  anti-pattern, with its test, file and line. We write each one down in a register, a plain text file, with the
  decision taken on it. Then a ratchet test compares what we find with the register. Like a ratchet, it turns one way
  only. It fails on any anti-pattern the register doesn't hold.

## intro: ArchUnit reads compiled code
- A library that checks rules about Java code
- It reads the compiled classes, and runs none of them
- Each rule is ordinary Java, checked in a test
- lesson: Architecture rules (architecture-rules)
Picture: robot
Say: ArchUnit is a library that checks rules about Java code. It reads the compiled classes, and runs none of them.
  Each rule is ordinary Java, checked in a JUnit test. The lesson on architecture rules uses it on an application's
  layers. Here, we point it at the old tests themselves.

## intro: What the checks read
- The checks never run the shop
- ArchUnit reads the old tests' compiled classes
- The ratchet compares each finding with the register
Diagram: The anti-pattern checks
Say: Now the checks. They never run the shop. Only the old tests are inside the frame, and ArchUnit reads them as
  compiled classes. So a test that checks nothing can't hide behind the lines it runs. The ratchet then compares each
  finding with the register.

Include: how-we-build

## closing: What these checks leave out
- Tests that reach shared systems: run them on a machine with no route out
- Copy-pasted tests: PMD's copy-paste detector finds them
- Coverage, reported with and without the tests in the register
Picture: files
Say: There are 7 common kinds of anti-pattern in tests. The lesson's checks find 5. Tests that reach shared systems show
  up when they run on a machine with no route out. PMD's copy-paste detector finds copy-pasted tests. And report
  coverage twice, with and without the tests in the register.

## closing: When to look for anti-patterns
- In discovery, before anyone trusts the coverage figure
- Triage: disabled tests go to the application's owner
- Waits and order go with the flaky tests
- We strengthen the rest
- Nothing deleted before the approval-test baseline exists
Picture: map
Say: When should you look for anti-patterns? [pause 1600ms] In discovery, before anyone trusts the coverage figure. Then
  triage each one. Disabled tests go to the application's owner, to switch back on or delete. Tests that wait or depend
  on order get fixed with the flaky tests, and we strengthen the rest. And we delete no test before the approval tests
  exist. They record what the code does today. An old test may be the only record of how the shop really behaves.

## closing: Where it came from
- Test smells were first catalogued in 2001, in a paper called Refactoring Test Code
- Gerard Meszaros's book xUnit Test Patterns gathered them in 2007
- ArchUnit has been on Maven Central since 2017
- ArchUnit's frozen rules work as a ratchet too
Picture: book
Say: Test smells were first catalogued in 2001, in a paper called Refactoring Test Code, written at a Dutch research
  institute. Gerard Meszaros's book, xUnit Test Patterns, gathered many more in 2007. ArchUnit has been on Maven Central
  since 2017. Its own frozen rules work as a ratchet too: they record today's broken rules, and fail only on new ones.

## closing: Find out more
- https://www.archunit.org/userguide/html/000_Index.html — ArchUnit's user guide, with frozen rules
- https://pmd.github.io/pmd/pmd_userdocs_cpd.html — PMD's copy-paste detector
- {lessons-repo}/tree/main/lessons/anti-patterns-in-existing-tests — run this lesson yourself: its tests and examples
- Exercise: count mocks made by calling the mock method; the README has the steps and the answer
Picture: globe
Say: To find out more, start with ArchUnit's user guide, and PMD's copy-paste detector. The links on screen also take
  you to this lesson's test code, to run yourself. And try the exercise in the README: count the mocks a test class
  makes by calling mock, as well as its annotated fields.
