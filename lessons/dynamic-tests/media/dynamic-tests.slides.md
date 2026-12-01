# Slides: dynamic tests

Sources: junit.org, the JUnit user guide (dynamic tests with @TestFactory, part of JUnit Jupiter since JUnit 5 in 2017;
JUnit 6 is the current generation).

## intro: Dynamic tests
- The problem: letters go out to Mr Patrick O'brien
- The fix: one test for each example file
- The tool: JUnit
Picture: road
Say: We're going to look at dynamic tests: tests that JUnit makes while it runs, one for each example in a folder. We'll
  see names printed wrong on letters, and how one test for each example file finds every name that goes wrong.

## intro: Our example: names on letters
- Customer records are stored as SURNAME,FIRST NAME,TITLE, in capitals
- Letters need the name written properly: Mr Patrick O'Brien
- A folder of example files shows the expected name for each record
Picture: statement
Say: Our example writes names on letters. The old system stores customer records as surname, first name, and title, all
  in capitals. Letters need the name written properly, such as Mister Patrick O'Brien. And a folder of example files
  shows the expected name for each record.

## intro: What goes wrong with the names
- O'BRIEN comes out as O'brien, with a small b
- Names with hyphens go wrong the same way
- Today's test loops over every example in one test
- It stops at the first wrong name, so the rest stay hidden
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] The formatter writes O'Brien as O'brien, with a small b. Names with hyphens
  go wrong the same way. Today, one test loops over every example. It stops at the first wrong name, and its name doesn't
  say which file failed. So the other wrong names stay hidden until that one is fixed.

## intro: JUnit's test factory
- A method marked @TestFactory returns tests, rather than running them
- JUnit runs each one as a test of its own: a dynamic test
- Each has a name and the code to run
- One test per example file, named after the file
Picture: robot
Say: The fix is a JUnit test factory. A test factory is a method that returns tests, rather than running them. JUnit
  runs each one as a test of its own, and calls it a dynamic test, because it's made while the tests run. Each has a
  name, and the code to run. So the factory makes one test for each example file, named after the file.

## intro: The example tests
- The name formatter, inside the frame
- Each file gives a record and the expected name
- The loop and the factory run the same check
Diagram: The example tests
Say: Here's what the tests cover. The name formatter is inside the frame. The folder of examples sits outside it:
  each file gives a customer record, and the name expected on a letter. The loop and the test factory run the same
  check on the same files. What differs is how many tests JUnit counts, and reports.

Include: how-we-build

## closing: When to use dynamic tests
- When the test cases live in files: regression packs, sample messages, old bug reports
- Name each test after its file, so a failure points straight at it
- For test cases written in the test itself, parameterised tests are simpler
Picture: map
Say: When should you use dynamic tests? [pause 1600ms] When the test cases live in files: regression packs, sample
  messages, and old bug reports. Name each test after its file, so a failure points straight at it. And for test cases
  written in the test itself, parameterised tests are simpler.

## closing: Where they came from
- Part of JUnit since JUnit 5, in 2017
- They make tests from data found at run time, which fixed test methods can't
- JUnit 6 is the current generation
Picture: book
Say: Dynamic tests have been part of JUnit since JUnit 5, in 2017. They make tests from data found while the tests run,
  which fixed test methods can't do. JUnit 6 is the current generation.

## closing: Find out more
- https://junit.org — JUnit, with its user guide on dynamic tests
- {lessons-repo}/tree/main/lessons/dynamic-tests — run this lesson yourself: its test code and examples
- Exercise: add one example file, a record in lower case; the README has the steps and the answer
Picture: globe
Say: To find out more, read the JUnit user guide's section on dynamic tests. The links on screen also take you to this
  lesson's test code and examples, to run yourself. And try the exercise in the README: add one example file, a record
  in lower case, and see what today's formatter makes of it.
