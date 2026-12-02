# Generated test data

**Each test states only the fields it is about; a library fills in every other field, differently on each run, and a
seed repeats any run that fails.**

Old tests often build their data by hand: every field of an order, its customer and its address, typed out in every
test. The set-up is longer than the check, adding a field to a class means editing every test that builds one, and
worse, the data hides assumptions. Each test types the same kind of values every time, so a test can pass only because
a field it never mentions always holds one value, and the code's fault with any other value never shows.
[Instancio](https://www.instancio.org) (Apache License 2.0) is a library that creates an object with every field
filled with random values. A test sets the few fields its check depends on, and leaves the rest to Instancio. Each run
uses new values from a new seed, and when a test fails, Instancio's JUnit extension prints the seed, so the same data
can be made again.

## Run the example

```bash
./gradlew :lessons:generated-test-data:test -Pcode=today   # today's dispatch: the hand-built tests pass; the 3 Instancio tests fail, each with its seed
./gradlew :lessons:generated-test-data:test                # the fixed dispatch: all 8 tests pass, the hand-built ones and Instancio's
```

The example is an old outdoor shop's dispatch, in Australian cents: delivery within Australia costs A$9.95, and is free
for goods of A$100 or more; delivery to any other country costs A$29.95. An
[`Order`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/testdata/Order.java) has a
[`Customer`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/testdata/Customer.java), with the
address their bills go to, and an address to deliver to: two
[`Address`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/testdata/Address.java)es of six fields
each. The model classes use Lombok's `@Value` and `@Builder`, as many teams do for classes with more than a few fields.

- [`TodaysDispatch`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/testdata/today/TodaysDispatch.java)
  is today's code: it charges by the country of the customer's billing address, not the country the parcel goes to,
  and its label leaves out the second line of the address.
- [`HandBuiltDispatchTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/testdata/HandBuiltDispatchTest.java)
  is the "before": four tests, each building its order by hand, every field typed out. Each uses one address for both
  the bill and the delivery, and every second address line is empty. They pass on today's code.
- [`GeneratedDispatchTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/testdata/GeneratedDispatchTest.java)
  is the "after": the same three charges, with Instancio. Each test sets only what its check depends on: the delivery
  country, and the goods' value where the rate depends on it. A selector, `field(Address::getCountry)` within the scope
  of `Order::getDeliveryAddress`, sets the delivery address's country and leaves the billing address random. The test
  of an order abroad also bills the customer in Australia, so the two countries differ. Each failure message shows the
  whole order Instancio made.
- [`FixedDispatch`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/testdata/fixed/FixedDispatch.java)
  is the fix: it charges by the delivery address, and prints the second address line when there is one.

On today's code, the four hand-built tests pass, and all three Instancio tests fail. An order delivered to Australia
is charged A$29.95, because its billing address, filled in by Instancio, is in another country. An order delivered to
New Zealand, billed in Australia, is charged the domestic rate. They fail on every run, with different values each
time: Instancio's random text is never "Australia". After the tests, Instancio lists each failure as the annotation
that repeats it, with a new seed on every run, for example:

```text
3 tests failed. A failure can be reproduced by annotating the test method with @Seed:
  @Seed(4129834269566656377L) GeneratedDispatchTest.aSmallOrderInAustraliaPaysTheDomesticRate (seed source: random seed)
```

Put `@Seed(4129834269566656377L)` on the test, and it gets exactly the same order on every run until you take it off.
[The build](example/build.gradle.kts) shows that list: Instancio logs it as a warning, through SLF4J, and the lesson's
[`log4j2-test.xml`](example/src/test/resources/log4j2-test.xml) puts that one warning on screen. Instancio also
publishes each failed test's seed as a JUnit report entry, which IDEs and test reports can show.

The fix needs no change to the Instancio tests, and they are shorter than the hand-built ones. The newest field of an
order, a note for the courier, shows the other gain: no hand-built test sets it, so every one of them leaves it empty,
while every Instancio test fills it with a new value on each run, with no test changed.

The switch `-Pcode` chooses the main code and the tests: `-Pcode=today` runs today's dispatch with every test except
the exercise's answer; `-Pcode=answer` runs today's dispatch with the answer only; without it, the fixed dispatch runs
every test, the answer included.

## Exercise

Today's label has a second fault, hidden the same way: every hand-built address has an empty second line, so the label
test passes although today's label never prints that line.

1. Add a test beside [`GeneratedDispatchTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/testdata/GeneratedDispatchTest.java)
   that lets Instancio make any order at all, and checks that the label holds every line of its delivery address.
2. Run it against today's dispatch, and read which line is missing; put the seed it prints on the test, and run it
   again to get the same address.
3. Compare with the answer, [`LabelAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/testdata/answer/LabelAnswerTest.java),
   which runs against today's dispatch with:

```bash
./gradlew :lessons:generated-test-data:test -Pcode=answer   # today's dispatch: the label leaves out the second address line, so the 1 test fails, with its seed
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/generated-test-data.html) (its
  source is [`media/generated-test-data.deck.html`](media/generated-test-data.deck.html)). Arrow keys move between
  slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **Old tests whose set-up is longer than their check:** replace the hand-typed fields with generated ones, and keep
  only the values each check depends on.
- **Models that keep growing fields:** a generated object fills a new field in every test at once, with no test edited.
- **Before you rely on tests no one has reviewed:** generated values try what hand-built data never did, and show which
  tests passed only because of a value they never mention.
- **State every value the check depends on,** and nothing else. A test that fails on fixed code with generated data is
  telling you it depends on a field it doesn't set: set it, or the check is wrong.
- **Not for rules over many inputs:** a property-based testing tool such as jetCheck tries a rule on many inputs and
  shrinks a failure to the smallest one. Generated test data gives each example test one fresh object per run.
- **Not instead of stand-ins:** a mock or a fake stands in for something the code calls; Instancio makes the data the
  code is given.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of Instancio built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| Instancio (`instancio-junit`) | 5.6.0 | 5.6.0 |

Instancio 6 is built for Java 17; 5.6.0 is the last release built for Java 8, and works with JUnit 5. On JUnit 4, use
`instancio-core` with its seed set by hand (`withSeed`), as the JUnit extension needs JUnit 5 or later. Lombok's
`@Value` and `@Builder` run on Java 8 as they are.

## Find out more

- [Instancio](https://www.instancio.org), its [user guide](https://www.instancio.org/user-guide/) (selectors, the JUnit
  extension, seeds and settings) and its [source and history](https://github.com/instancio/instancio)
- Nat Pryce, [Test Data Builders: an alternative to the Object Mother pattern](http://www.natpryce.com/articles/000714.html)
  (2007): set-up that "fills the tests with lots of unnecessary information that has nothing to do with the behaviour
  being tested"
- Martin Fowler, [Object Mother](https://martinfowler.com/bliki/ObjectMother.html) (2006), on shared factories of test
  objects, and their coupling to the exact data
- Gerard Meszaros, [*xUnit Test Patterns*](http://xunitpatterns.com) (2007): the obscure test, whose irrelevant
  information hides what affects its result, and the generated value, made afresh each time a test runs
- The toolkit's [property-based testing technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/property-based-testing/technique.yaml),
  the nearest to generated test data: inputs made by a library, repeatable from a seed
