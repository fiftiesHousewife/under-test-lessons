# Slides: Tags: fast tests first, slow tests apart

Sources: the JUnit user guide (tagging and filtering with @Tag; meta-annotations and composed annotations, such as a
@Fast annotation made from @Tag("fast"); @Tag described as like TestNG's test groups and JUnit 4's categories; JUnit 5
in 2017; JUnit 6 is the current generation), and Gradle's user guide on testing in Java projects (test grouping with
includeTags and excludeTags in useJUnitPlatform; a test task of your own, given the test classes and class path).

## intro: Tags: fast tests first
- The problem: every change waits for the slow tests
- The fix: label the slow tests
- The tools: JUnit and Gradle
Picture: road
Say: This lesson covers JUnit tags: labels that let the build run the fast tests first, and the slow ones apart. We'll
  see every change wait for the slow tests, and how one label and the build fix it.

## intro: Our example: a shop's stock check
- Before taking an order, the shop asks the warehouse: is there enough?
- The quick tests use a warehouse kept in memory, which answers at once
- The slow tests use the warehouse's own test system: worth keeping, because it's the real thing
Picture: basket
Say: Our example is an online shop's stock check. Before it takes an order, the shop asks the warehouse whether there is
  enough of the item. The quick tests use a warehouse kept in memory, which answers at once. The slow tests use the
  warehouse's own test system. They're worth keeping, because they check the real thing.

## intro: Every run waits for the warehouse
- The 4 quick tests take thousandths of a second
- The 2 slow tests wait 2 seconds each for the warehouse
- Today's build runs them all, on every change
- So every run is as slow as the slowest test
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] The 4 quick tests take a few thousandths of a second each. The 2 slow tests
  each wait 2 seconds for the warehouse's test system to start. Today's build runs all of them, together, after every
  change. So every run is as slow as the slowest test.

## intro: JUnit's tags
- A tag is a label on a test, or on a whole test class
- @Tag gives the label a name, such as slow
- An annotation of our own can carry it, so the name is written once
Picture: robot
Say: JUnit's answer is a tag. A tag is a label, on one test or on a whole test class. JUnit's tag annotation gives it
  a name, such as slow. And an annotation of our own can carry the tag, so its name is written only once.

## intro: Gradle's tag filters
- A test task can leave out the tests with a tag
- Or run only the tests with that tag
- One task for the quick tests, on every change
- A second for the slow ones, which the check task runs
Picture: switch
Say: Gradle does the rest. Its test task can leave out every test with a given tag, or run only those tests. So one
  task runs the quick tests, on every change. A second task runs the slow ones. The check task depends on it, so
  continuous integration still runs them.

## intro: The quick tests
- The stock check, inside the frame
- A stub warehouse: a map kept in memory
- It answers at once
Diagram: The quick tests
Say: Here's what the quick tests cover. The stock check is inside the frame. A stub stands in for the warehouse: a map
  kept in memory, which answers at once. So the quick tests check the stock check's own rules, in thousandths of a
  second, but never the real warehouse.

## intro: The slow tests
- The stock check and the warehouse, inside the frame
- The warehouse's own test system, the real thing
- It takes 2 seconds to start, before every test
Diagram: The slow tests
Say: The slow tests cover more. The frame takes in the warehouse too, through its own test system. So they check the
  stock check against the real thing, which makes them worth keeping. But the test system takes 2 seconds to start,
  before every test.

Include: how-we-build

## closing: When to use tags
- When some tests take seconds and the rest take milliseconds
- Keep the names few and plain, such as the word 'slow', written once in your own annotation
- Make sure something still runs the slow tests: the check task, in continuous integration
Picture: map
Say: When should you use tags? [pause 1600ms] When some tests take seconds, and the rest take thousandths of a second.
  Keep the tag names few and plain, such as the word 'slow', and write each one once, in an annotation of your own. And
  make sure something still runs the slow tests, such as the check task in continuous integration.

## closing: Where it came from
- JUnit 4 had categories
- TestNG had test groups
- JUnit 5, in 2017, brought tags
- JUnit 6 is the current generation
Picture: book
Say: JUnit 4 had categories for this, and TestNG had test groups. JUnit 5, in 2017, brought tags. JUnit 6 is the current
  generation.

## closing: Find out more
- https://docs.junit.org/current/writing-tests/tagging-and-filtering.html — JUnit's user guide on tags
- https://docs.gradle.org/current/userguide/java_testing.html#test_grouping — Gradle's guide to test grouping
- {lessons-repo}/tree/main/lessons/junit-tags — run this lesson yourself: its test code and examples
- Exercise: tag one slow test in a class of quick ones; the README has the steps and the answer
Picture: globe
Say: To find out more, read the JUnit user guide's section on tagging and filtering, and Gradle's guide to grouping
  tests. The links on screen also take you to this lesson's test code and examples, to run yourself. And try the
  exercise in the README: tag just one slow test in a class of quick ones, so the quick task still runs the rest.
