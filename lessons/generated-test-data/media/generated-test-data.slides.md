# Slides: generated test data

Sources: Instancio's website and user guide at instancio.org ("a Java library for automating test data setup" that
"creates fully-populated objects with random data"; by default every non-static field is populated, with non-null
values; selectors such as field(Person::getName), and within(scope(...)) to narrow one; a consistent seed for each
object graph, random on each run; the JUnit extension, InstancioExtension, publishes a failed test's seed as a report
entry, "Test method '...' failed with seed: ...", and logs a summary, "A failure can be reproduced by annotating the
test method with @Seed"; seed precedence, withSeed, Keys.SEED, @WithSettings, @Seed, a global seed, then a random one);
Instancio's source on GitHub (github.com/instancio/instancio, Apache License 2.0, "a library that creates fully
populated objects for your unit tests", repository created in March 2022; the seed summary logged as a warning, under
org.instancio.log.test.failure.seed); Maven Central (org.instancio:instancio-junit, first release 1.1.0 in April 2022;
6.2.2, November 2026, built for Java 17 and JUnit 6.1; 5.6.0, May 2026, the last release built for Java 8; developers
Arman Sharif and Claudio Nave); Nat Pryce, "Test Data Builders: an alternative to the Object Mother pattern", posted 27
August 2007 on natpryce.com (hand-built set-up "fills the tests with lots of unnecessary information that has nothing
to do with the behaviour being tested. It also makes tests brittle"; a builder initialises its values to commonly used
or safe values); Martin Fowler, "Object Mother", bliki, 24 October 2006 (a class that creates example objects for
tests; the name coined on a ThoughtWorks project at the turn of the century; a paper by Peter Schuh and Stephanie Punke
for XP Universe; many tests depend on the exact data in the mothers); Gerard Meszaros, xUnit Test Patterns,
Addison-Wesley, 2007, and xunitpatterns.com (Obscure Test, caused by Irrelevant Information; Generated Value, "generate
a suitable value each time the test is run").

## intro: Generated test data
- The problem: old tests that type out every field of their data
- The set-up is longer than the check, and breaks when a class grows
- Worse, the same values every time hide what the code gets wrong
- The tool: Instancio, which fills in the rest
Picture: road
Say: Here, we look at generated test data, with a library called Instancio. [pause 600ms] Old tests often build
  their data by hand. Every field of an order, its customer and its address, typed out in every test. The set-up is
  longer than the check, and every new field means editing every test. [pause 600ms] Worse, the data is the same
  every time, so it hides faults. Instancio lets each test state only what it's about, and fills in the rest.

## intro: Our example: a shop's dispatch
- An old outdoor shop in Australia sends out its orders
- Within Australia: A$9.95, and free from A$100
- Anywhere else: A$29.95, never free
- An order holds two addresses: the customer's, and where it goes
Picture: basket
Say: Our example is an outdoor shop in Australia, and the old code that sends out its orders. Delivery within
  Australia costs 9 Australian dollars 95, and it's free for goods of 100 dollars or more. Delivery anywhere else
  costs 29 dollars 95. [pause 600ms] Each order holds two addresses. One is the customer's own, where the bills go.
  The other is where the parcel goes.

## intro: What hand-built data hides
- Every hand-built test uses one address for both
- Billed in Sydney, sent to Sydney: A$9.95
- Billed in Auckland, sent to Sydney: which rate?
- No hand-built test asks, so a wrong answer passes
Picture: magnifier
Say: The shop's tests build each order by hand, and every one uses the same address twice: for the bill, and for the
  parcel. [pause 600ms] Billed in Sydney, sent to Sydney? 9 dollars 95. But billed in Auckland, and sent to Sydney?
  [pause 1600ms] The parcel stays in Australia, so it should be the same. The tests never ask. So if the code reads
  the wrong address, every test still passes.

## intro: When to use generated test data
- Old tests whose set-up is longer than their check
- Models that keep growing new fields
- Before relying on tests no one has reviewed
- Anywhere a test's data could hide a fixed value
Picture: map
Say: When does generated test data help? [pause 1s] In old tests whose set-up is longer than their check. In models
  that keep growing new fields, where every new field means editing every test. [pause 600ms] And before you rely on
  tests no one has reviewed. Generated values try what hand-built data never did, and show which tests passed only
  because of a value they never mention.

## intro: Data, not stand-ins
- A mock or a fake stands in for a part the code calls
- Generated test data is what the code is given: orders, customers
- Most tests need both, and they work together
Picture: twins
Say: How is this different from a mock? [pause 1s] A mock, or a fake, stands in for a part of the system the code
  calls, such as a payment service. Generated test data is something else. It's the data the code is given: the
  orders, the customers and their addresses. [pause 600ms] Most tests need both, and the two work well together.

## intro: Examples, not rules
- Property-based testing checks a rule on hundreds of inputs
- It shrinks a failure to the smallest input that breaks the rule
- Generated test data keeps the example test you have
- It gives that test one fresh object, every run
Picture: scales
Say: And how is it different from property-based testing? [pause 1s] A property-based test states a rule, and a tool
  checks it on hundreds of inputs. When one breaks it, the tool shrinks it to the smallest input that still fails.
  [pause 600ms] Generated test data keeps the example tests you already have, each with its own expected answer. It
  just gives each test a fresh object, with new values, every time it runs.

## intro: What Instancio does
- Makes an object of any class, with every field filled
- Random values, different on every run
- The test sets only the fields its check depends on
- A selector picks a field, even inside one address
Picture: robot
Say: So what does Instancio do? [pause 1s] Give it a class, and it makes an object with every field filled, all the
  way down, with random values that change every run. [pause 600ms] The test sets only the fields its check depends
  on. A selector picks which field to set, and it can pick a field inside one address and not the other.

## intro: A seed repeats a run
- Each run's random values come from a seed, a starting number
- When a test fails, Instancio prints its seed
- Put the seed on the test, and it gets the same data every run
- Take it off again once the fault is fixed
Picture: dice
Say: Random data raises a fair question. If a test fails, how do we get the same data back? [pause 1s] Every run's
  values come from a seed: a starting number for the random values. When a test fails, Instancio's JUnit extension
  prints its seed. [pause 600ms] Put that seed on the test, and it gets exactly the same data on every run, until you
  take it off.

## intro: The hand-built tests
- The dispatch and its rates, inside the frame
- The order each test types out, inside it too
- One address for the bill and the parcel alike
Diagram: The hand-built tests
Say: Here's what the hand-built tests cover. The dispatch and its rates are inside the frame, with the order each test
  types out. Every one of those orders uses one address twice. So the billing country is always the delivery country,
  and a dispatch that reads the wrong one still passes.

## intro: The Instancio tests
- The same dispatch and rates, inside the frame
- Instancio makes the order, every field at random
- The billing country changes on every run
Diagram: The Instancio tests
Say: The Instancio tests have the same frame. What changes is the order. Instancio makes it, with every field filled at
  random, and the test sets only the delivery country and the value of the goods. So the billing address is somewhere
  new on every run, and a dispatch that reads it gets caught.

## intro: What we'll do in the code
- Add Instancio to the build, and show its seeds
- Read the model, today's code and its hand-built tests
- Write the same tests with Instancio, and run them on today's code
- Run them on the fix, and add a field to the model
Picture: checklist
Say: Here's what we'll do in the code. [pause 600ms] First, we add Instancio to the build, and put its seeds on
  screen. Then we read the model, today's code, and its hand-built tests. Next, we write the same tests with
  Instancio, and run them all on today's code. Finally, we run them on the fix, and see what adding a field costs.

Include: how-we-build

## closing: Where the idea came from
- Object Mother: shared factories of test objects, from about 2000
- Test Data Builders: Nat Pryce, in 2007, safe values for the rest
- Generated values in xUnit Test Patterns, by Gerard Meszaros, in 2007
- Instancio: Arman Sharif's library, first released in 2022
Picture: book
Say: The problem is as old as unit tests. Around 2000, a ThoughtWorks project named the Object Mother: one class
  that makes the example objects every test uses. [pause 600ms] In 2007, Nat Pryce wrote about test data builders,
  which fill every field with a safe value, so a test states only what differs. The same year, Gerard Meszaros
  described generated values, made afresh each time a test runs. [pause 600ms] Instancio, written by Arman Sharif,
  first came out in 2022. It fills every field for you, at random, with a seed to repeat a run.

## closing: Find out more
- https://www.instancio.org — Instancio's website
- https://www.instancio.org/user-guide/ — Instancio's user guide: selectors, the JUnit extension, seeds
- http://www.natpryce.com/articles/000714.html — Nat Pryce on test data builders
- https://martinfowler.com/bliki/ObjectMother.html — Martin Fowler on the Object Mother
- {lessons-repo}/tree/main/lessons/generated-test-data — run this lesson yourself: its test code and examples
- Exercise: catch the label's missing address line with Instancio, then pin its seed; the README has the steps
Picture: globe
Say: To find out more, follow the links on screen: Instancio's website and user guide, and two classic pieces on
  test data. And try the exercise in the README: write an Instancio test of the parcel's label, find the address
  line today's code leaves out, and pin the seed that found it.
