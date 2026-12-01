# Slides: old command-line programs

Sources: github.com/webcompere/system-stubs, its README and History.md (MIT licence; needs Java 11 or later; a fork of
Stefan Birkner's System Lambda, made with his agreement, building on his System Rules for JUnit 4; environment
variables intercepted with Byte Buddy since the JDK's reflection limits from JDK 16; SystemExit works through a stub
security manager); Maven Central (uk.org.webcompere:system-stubs-jupiter 2.1.8); stefanbirkner.github.io/system-rules
(JUnit rules for code that uses java.lang.System: standard output, error and input, System.exit, properties and
environment variables); openjdk.org/jeps/486 (JEP 486, Permanently Disable the Security Manager, Java 24: installing
one at run time throws UnsupportedOperationException); the lesson's own runs on Java 25 (System Stubs' environment
variables, standard input and output work; its SystemExit fails with UnsupportedOperationException).

## intro: Old command-line programs
- The problem: the nightly program is never tested whole
- The fix: run the whole program
- The tool: System Stubs
Picture: road
Say: Let's look at testing an old command-line program whole: its settings, its input, its output, and the code it ends
  with. System Stubs is a test library that gives a program its own settings, input and output. We'll see a nightly
  import that's never tested whole. Then System Stubs runs the whole program inside a test.

## intro: Our example: a nightly payments import
- Payments arrive on standard input, one per line: an account and an amount in paise
- The largest payment allowed comes from an environment variable
- It prints each payment accepted, and stops with exit code 1 at one over the limit
- A script runs it nightly, and reads the exit code: 0 means done, 1 means look
Picture: statement
Say: Our example is a nightly payments import. Payments arrive on standard input, the stream a program reads its data
  from, one per line: an account, and an amount in paise. A hundred paise make 1 rupee. The largest payment allowed
  comes from an environment variable, a setting the script passes in. The program prints each payment it accepts, and
  a total. At the first payment over the limit, it stops, with exit code 1. The exit code is the code a program ends
  with. A script runs the import every night, and reads that code. 0 means done. 1 means a person must look.

## intro: What the tests leave out
- The tests check the pieces: one line, and the limit
- Nothing checks the limit's variable, the input or the output
- Nothing checks the exit code the script reads
- The program's own exit would end the test run
Picture: magnifier
Say: So what's missing? [pause 1600ms] The tests check the pieces: reading one line, and checking a payment against
  the limit. Nothing checks that the program reads its limit from the environment, takes its payments from standard
  input, or prints the right lines. Nothing checks the exit code the script relies on. And a test can't simply run the
  program, because its call to Java's exit would end the whole test run.

## intro: System Stubs
- A test library for code that uses Java's System class
- It sets environment variables, and gives the input
- It catches what the program prints
- It puts the real ones back after every test
Picture: robot
Say: System Stubs is a test library for code that uses Java's System class. It sets environment variables, gives the
  program its standard input, and catches what it prints. Each of these is a stub, a stand-in that gives fixed answers.
  After every test, System Stubs puts the real ones back.

## intro: The exit needs one small change
- Java's exit ends the whole process, test run included
- System Stubs once caught it with the security manager
- Java 24 permanently disabled the security manager
- So the program is handed its exit instead
Picture: door
Say: The exit is harder. Java's exit ends the whole process, and the test run with it. System Stubs used to catch it
  with the security manager, which Java 24 permanently disabled. So we make one small change to the program: we hand it
  its exit. In a test, that exit only records the code.

## intro: The piece tests
- Only the payment code, inside the frame
- The tests call it directly
- The program never runs
Diagram: The piece tests
Say: Here's what the piece tests cover. Only the payment code is inside the frame: reading a line, and checking the
  limit. The tests call it directly, so the program never runs. Its environment, its input, its output and its exit all
  go untested.

## intro: The whole-program test
- The program and its pieces, inside the frame
- System Stubs for the limit, the input and the output
- A recording exit, which keeps the code
Diagram: The whole-program test
Say: Now the whole-program test. The program and its pieces are inside the frame. System Stubs stands in for the
  environment, the input and the output. In place of Java's exit, the test hands the program an exit that keeps the
  code, as a mock does. A mock is a stand-in that records how it was called. So the test checks everything the script
  relies on.

Include: how-we-build

## closing: When to test a program whole
- Before changing an old program that scripts or schedulers run
- First, pin down its output and exit codes with System Stubs, changing nothing else
- Then make one small change: hand the program its exit, so it ends in one place
Picture: map
Say: When should you test a program whole? [pause 1600ms] Before changing an old program that scripts or schedulers rely
  on. First, pin down what it prints and how it ends, with System Stubs, changing as little as you can. Then make one
  small change: hand the program its exit, so it ends in one place. After that, you can test every other change safely.

## closing: Where System Stubs came from
- Stefan Birkner's System Rules, JUnit 4 rules for code that uses System
- Then his System Lambda, and System Stubs, a fork made with his agreement
- Free under the MIT licence
- Needs Java 11 or later
Picture: book
Say: System Stubs grew from Stefan Birkner's System Rules, a set of JUnit 4 rules for code that uses Java's System
  class, and then from his System Lambda. System Stubs is a fork of System Lambda, made with his agreement, and adds
  JUnit 5 support. It is free under the MIT licence, and needs Java 11 or later.

## closing: Find out more
- https://github.com/webcompere/system-stubs — System Stubs, with its guide
- https://openjdk.org/jeps/486 — why Java 24 permanently disabled the security manager
- {lessons-repo}/tree/main/lessons/old-command-line-programs — run this lesson yourself: its test code and examples
- Exercise: pin what the program does when its limit isn't set; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the System Stubs guide. The links on screen also explain why the security manager is
  gone, and take you to this lesson's test code and examples, to run yourself. And try the exercise in the README: pin
  what the program does on a night when its limit isn't set.
