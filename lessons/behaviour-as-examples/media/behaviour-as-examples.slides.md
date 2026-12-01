# Slides: behaviour written down as examples

Sources: the JUnit User Guide, "Parameterized Classes and Tests" (docs.junit.org: @CsvFileSource reads rows from a file,
numLinesToSkip skips the header, text arguments quoted in display names from JUnit 6.0); cucumber.io ("Cucumber is a
tool that supports Behaviour-Driven Development", Gherkin's plain-text feature files); github.com/cucumber/cucumber-jvm
(Cucumber for the JVM, MIT licence, io.cucumber on Maven Central, a JUnit Platform engine); Wikipedia, "Framework for
integrated test" (Ward Cunningham invented Fit in 2002; customers' examples in tables); Dan North, "Introducing BDD",
dannorth.net, first in Better Software magazine, March 2006; Gojko Adzic, "Specification by Example", Manning, 2011
(gojko.net).

## intro: A refund, or store credit
- Soon after buying: a refund to the card
- Once more time has gone by: store credit, to spend in the shop
- Between the two is a boundary: the day the answer changes
Picture: scales
Say: We're going to look at writing a business rule down as examples, and running each one as a test, with JUnit.
  [pause 1s] A returned item can be refunded to the card. [pause 800ms] But if more time has gone by, the customer gets
  store credit instead, to spend in the shop. [pause 1s] Between the two is a boundary: the day the answer changes.

## intro: Our example: a shop's refunds
- Within 30 days, with a receipt: a refund to the card
- Within 30 days, without a receipt: store credit
- Later, with a receipt: store credit
- Later, without one: nothing
Picture: statement
Say: Our example is the shop's refund rules. [pause 800ms] Within 30 days, with a receipt: a refund to the card.
  [pause 800ms] Within 30 days, without a receipt: store credit. [pause 800ms] Later, with a receipt: store credit.
  [pause 800ms] Later, without one: nothing.

## intro: The boundary, day by day
- Day 29, with a receipt: a refund to the card
- Day 31, with a receipt: store credit
- Day 30, with a receipt: which?
Picture: scales
Say: Let's look at the boundary, day by day. [pause 800ms] On day 29, with a receipt, it's a refund to the card.
  [pause 800ms] On day 31, it's store credit. [pause 800ms] But on day 30? [pause 1600ms] The rule says within 30 days.
  [pause 600ms] It doesn't say whether the 30th day counts. [pause 800ms] Bugs gather at boundaries like this.

## intro: What goes wrong on day 30
- On day 30, with a receipt, the tills give store credit
- The returns team means a refund to the card
- The tests were written from the code, so they agree with it
- They try 5 days and 60 days, far from day 30
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] On day 30, with a receipt, the tills give store credit. The returns team owns
  the rules, and it means a refund to the card. The tests can't catch it. They were written by reading the code, so
  they agree with it, mistakes and all. And they try 5 days and 60 days, far from the boundary.

## intro: JUnit reads the team's table
- The returns team writes each example as a row of a table
- A parameterised test runs once for each row
- A file source reads the rows from the team's file
- Each run is named in the team's words
Picture: robot
Say: The fix is to test the team's own examples, with JUnit. The returns team writes each one as a row of a table, a
  file of comma-separated values they can open in a spreadsheet. A parameterised test runs once for each row. JUnit's
  file source reads the rows from the file. And each run is reported by the team's own name for the example.

## intro: The weak tests
- The refund rules, inside the frame
- Answers a developer read from the code
- 5 days and 60 days: day 30 never runs
Diagram: The weak tests
Say: Here's what the weak tests cover. The refund rules are inside the frame. A developer wrote the expected answers by
  reading the code, not the returns team's rules, so the tests agree with the code. And they try only 5 days and 60
  days, so day 30 never runs. What will catch the bug is a day 30 row, with the answer the returns team gives.

## intro: The strong test
- The same refund rules as the weak tests
- The test reads the returns team's table
- One run for each row, day 30 included
Picture: table
Say: The strong test covers the same refund rules as the weak tests. What changes is where the answers come from. The
  test reads the returns team's table, and runs once for each row. Day 30 is one of the rows, and its answer comes from
  the team: a refund to the card.

Include: how-we-build

## closing: When to use it
- For rules the business owns: prices, refunds, eligibility, deadlines
- Start with a JUnit table
- When an example fails, ask the experts, don't delete it
- Choose Cucumber only when business people read or write the examples themselves
Picture: map
Say: When should you write behaviour down as examples? [pause 1600ms] For rules the business owns, such as prices,
  refunds, who is eligible, and deadlines. Start with a JUnit table. When an example fails, take it to the experts.
  Either the code is wrong, or the rule has changed, and only they can say which. Don't delete it. Choose Cucumber,
  which runs examples written as plain sentences, only when business people read or write the examples themselves.

## closing: Where the idea came from
- Ward Cunningham's Fit, in 2002: customers' examples in tables, run against the code
- Dan North introduced behaviour-driven development in 2006: given, when, then
- Gojko Adzic's book Specification by Example, in 2011
Picture: book
Say: Ward Cunningham's tool Fit, in 2002, let customers write examples in tables and run them against the code. [pause
  600ms] In 2006, Dan North introduced behaviour-driven development. Each example has three parts: given how things
  stand, when something happens, then what should follow. [pause 600ms] Cucumber is a tool for that way of working. And
  Gojko Adzic's book, Specification by Example, in 2011, showed how teams work this way.

## closing: Find out more
- https://docs.junit.org/current/writing-tests/parameterized-classes-and-tests.html — JUnit's parameterised tests
- https://cucumber.io/docs/ — Cucumber, for examples written as sentences
- https://gojko.net/books/specification-by-example/ — Specification by Example, by Gojko Adzic
- {lessons-repo}/tree/main/lessons/behaviour-as-examples — run this lesson yourself: its test code and examples
- Exercise: add the example for the 30th day without a receipt; the README has the steps and the answer
Picture: globe
Say: To find out more, start with JUnit's guide to parameterised tests, and Cucumber's documentation. Gojko Adzic's book
  shows how whole teams write their rules down as examples. The links on screen also take you to this lesson's test code
  and examples, to run yourself. And try the exercise in the README: add the example for the 30th day without a receipt.
