# Slides: fake behind an interface

Sources: Martin Fowler, "Mocks Aren't Stubs" (martinfowler.com, 2007) for the names of test doubles; Gerard Meszaros,
xUnit Test Patterns (2007), which defines fakes; ArchUnit (archunit.org: rules about a code base's structure, checked
in a unit test against the compiled classes) for keeping connection code behind the interface; site.mockito.org
(Mockito makes stand-ins for interfaces and classes, and checks the calls they received).

## intro: Fake behind an interface
- A shop takes an order of 150 francs
- Its fraud check never arrives
- The test of that code passes
Picture: road
Say: In this lesson, we look at putting a fake behind an interface. A fake is a small working stand-in for a system the
  code talks to, such as a message queue. [pause 600ms] Here is what it catches. A shop takes an order of 150 Swiss
  francs. Its fraud check never arrives. And the test of that code passes.

## intro: Our example: orders on a message queue
- Every order is sent to the warehouse
- Orders of CHF 100 or more are also sent for a fraud check
- The queue delivers messages only when they are committed
Picture: basket
Say: Our example sends orders on a message queue. Every order goes to the warehouse. Orders of 100 Swiss francs or more
  also go for a fraud check. And the queue holds the messages it is sent. It delivers them only when the code commits.

## intro: Why the fraud check never arrives
- Today's code commits after the warehouse message
- Then it sends the fraud check message
- No commit follows, so the queue never delivers it
- The test checks only that each call was made
Picture: magnifier
Say: So why does the fraud check never arrive? [pause 1600ms] Today's code sends the order to the warehouse, and
  commits. Only then does it send the fraud check message. No commit follows, so the queue never delivers it. Yet the
  test passes. It uses a mock, a stand-in that only records the calls the code makes. And every call was made.

## intro: Mocks, stubs and fakes
- A stand-in takes the place of a real part in a test
- A stub gives fixed answers
- A mock records its calls, so the test can check them
- A fake is a small working version of the real thing
Picture: twins
Say: A test can hand the code a stand-in, in place of a real part. Stand-ins come in a few kinds. A stub gives fixed
  answers. A mock records how it was called, so the test can check the calls. And a fake is a small working version of
  the real thing. It behaves like the real part, so the test checks what happened, not how.

## intro: Mockito makes the mocks
- A library that makes stand-ins for interfaces and classes
- The test tells it what to answer
- Afterwards, the test checks the calls it received
- lesson: Mockito well used (mockito-well-used)
Picture: robot
Say: Mockito is a library that makes stand-ins for Java interfaces and classes. A test tells the stand-in what to
  answer. Afterwards, it asks whether a call was made, and with what. The mock test in this lesson uses Mockito. The
  lesson on Mockito well used shows where a mock is the right choice.

## intro: What the mock test covers
- The order placement, inside the frame
- A Mockito mock behind the queue's interface
- It records each call, and delivers nothing
Diagram: The mock test
Say: Here's the mock test. The order placement is inside the frame. A Mockito mock stands in behind the queue's
  interface. It records each call, and delivers nothing. This test checks that each call was made, but not their order.
  Mockito could check the order too. But then each test would have to know the queue's rule, that only messages sent
  before a commit are delivered, and repeat it. The fake states that rule once.

## intro: What the fake test covers
- The same order placement as the mock test
- A fake queue behind the interface, in place of the mock
- It delivers on commit, as the real queue does
Picture: plug
Say: Now the fake test. It covers the same order placement as the mock test. But behind the interface, a fake queue
  takes the mock's place, kept in memory. Like the real queue, it holds each message until a commit, then delivers it.
  So the test checks what arrived, and the lost fraud check shows.

## intro: Keeping the fake in reach
- The real connection code sits behind the interface
- An architecture rule keeps everything else away from it
- ArchUnit checks that rule, in a test
Picture: layers
Say: A fake only helps if the code reaches the queue through the interface. So the real connection code sits behind it,
  and nothing else may use the queue's client library. ArchUnit is a library that checks rules like that one. It reads
  the compiled classes, and a test fails when a class breaks the rule.

Include: how-we-build

## closing: When to use a fake
- For systems the code talks to a lot: queues, stores, caches, file systems
- Keep the real connection code thin, behind the interface, and test it separately against the real system
- An ArchUnit rule stops other code reaching the real system directly
Picture: map
Say: When should you use a fake? [pause 1600ms] For systems your code talks to a lot: queues, stores, caches and file
  systems. Keep the real connection code thin, behind the interface, and test that part separately, against the real
  system. And an ArchUnit rule stops other code from reaching the real system directly.

## closing: Where the idea came from
- Gerard Meszaros named fakes among his test doubles, in xUnit Test Patterns, in 2007
- Martin Fowler's article, Mocks Aren't Stubs, explains the difference
- Fakes need no library: they are ordinary code
Picture: book
Say: Gerard Meszaros named fakes, among other kinds of test doubles, in his book, x Unit Test Patterns, in 2007. Martin
  Fowler explains the difference well, in his article called Mocks Aren't Stubs. And fakes need no
  library at all: they are ordinary code.

## closing: Find out more
- https://martinfowler.com/articles/mocksArentStubs.html — Mocks Aren't Stubs
- {lessons-repo}/tree/main/lessons/fake-behind-an-interface — run this lesson yourself: its test code and examples
- Exercise: test an order of exactly CHF 100 against the fake queue; the README has the steps and the answer
Picture: globe
Say: To find out more, read Martin Fowler's article called Mocks Aren't Stubs. The links on screen
  also take you to this lesson's test code and examples, to run yourself. And try the exercise in the README: check that
  an order of exactly 100 francs reaches the fraud check.