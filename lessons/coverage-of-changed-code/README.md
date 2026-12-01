# Coverage of changed code

**Gate only what a change touches: its classes must be fully covered, and every bug PIT plants in them caught.**

On an old code base, overall coverage and mutation scores are low, and no team can raise them at once. A whole-module
gate, such as the usual 80% line coverage, can never pass, so it gets turned off, and then nothing checks the new code
either. The answer is to apply the gates only to what each change touched. Git lists the files a branch changed;
[PIT](https://pitest.org/), the mutation testing tool, plants small bugs (mutations) only in those classes, so it stays
quick; JaCoCo's coverage check counts only those classes; and a gate fails the build if any planted bug in them
survives. This lesson builds on [Mutation testing](../mutation-testing/README.md), which explains PIT.

To set it up in your own build, apply Gradle's own `jacoco` plugin and the
[Gradle PIT plugin](https://gradle-pitest-plugin.solidsoft.info/) (`info.solidsoft.pitest`, in the version catalogue
as `libs.plugins.pitest`), and point PIT's `targetClasses` at the changed classes:
[`pit-and-jacoco-in-your-build.gradle.kts`](pit-and-jacoco-in-your-build.gradle.kts) has the blocks to copy. The
lesson's own build gets the same `pitest` task from the plugin every lesson applies, and passes PIT the same choice as
`--excludedClasses`: every class the change didn't touch.

## Run the example

```bash
./gradlew :lessons:coverage-of-changed-code:jacocoTestCoverageVerification -PwholeModule   # the old gate, every class: 27% of lines run, below its 80%, so it stops the build
./gradlew :lessons:coverage-of-changed-code:jacocoTestCoverageVerification                # the changed class only: every line runs, and the gate passes
./gradlew :lessons:coverage-of-changed-code:pitest -Pcode=today   # the change's weak test: 100% line coverage, but 5 of 11 planted bugs survive and the gate stops the build
./gradlew :lessons:coverage-of-changed-code:pitest                # the strong test: all 11 planted bugs caught, the gate passes
```

Every line PIT's summary reports is in `BulkDiscount`, the one class the change touched; the old classes are never
mutated. With the weak test:

```text
Line coverage: 8 of 8 lines run by the tests (100%)
Planted bugs:  11, caught 6, missed 5
...
Missed - every test that ran still passed:
  line 17  if (quantity >= SMALL_BULK) {            boundary moved by one  passed: smallLinePaysSomething and 1 more
...
> 5 of 11 planted bugs in the changed classes survived
```

`./gradlew :lessons:coverage-of-changed-code:check` also runs JaCoCo's coverage check on the changed classes only,
asking for every line of them to run. The old classes have no tests and are left out, so it passes.

The example is an online shop's old pricing module, with no tests:
[`DeliveryCharge`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/changedcode/DeliveryCharge.java),
[`VatRates`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/changedcode/VatRates.java) and
[`OrderLines`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/changedcode/OrderLines.java).

- [`BulkDiscount`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/changedcode/BulkDiscount.java)
  is the change: 10 or more of an item get 5% off the line, 50 or more get 10%.
- [The build file](example/build.gradle.kts) works out the classes the change touched: PIT leaves every other class
  out (`--excludedClasses`), and the gate after PIT and the coverage check's classes come from the same list.
- [`BulkDiscountWeakTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/changedcode/BulkDiscountWeakTest.java)
  is the "before" (`-Pcode=today`): the change's own test, which runs every new line and checks nothing exact.
- [`BulkDiscountStrongTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/changedcode/BulkDiscountStrongTest.java)
  is the "after": both sides of each boundary (9 and 10 items, 49 and 50), and exact prices.

Here the code stays the same and the change's test changes, so `-Pcode=today` chooses the weak test.

### Where the list comes from

Given `-PchangedSince=origin/main`, the build asks git itself which Java files under `src/main/java` the branch
changed, compared with the main branch (`git diff --name-only origin/main...HEAD`), and takes their class names. It
needs no extra service: CI checks out enough history to see the main branch (for example a full fetch, not a shallow
one). Without `changedSince`, the lesson names its example's change, `BulkDiscount`, so it gives the same result on
every run whatever the repository's own history.

## Exercise

The change's weak test lets 5 of the 11 planted bugs through, so the gate stops the build. One more test, with exact
line totals on both sides of each boundary, is enough to get it to pass.

1. Run `./gradlew :lessons:coverage-of-changed-code:pitest -Pcode=today` and read the "Missed" list: lines 14, 17, 25
   and 26 of [`BulkDiscount`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/changedcode/BulkDiscount.java).
2. Add one test to [`BulkDiscountWeakTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/changedcode/BulkDiscountWeakTest.java)
   that checks the exact `lineTotal` for 9, 10, 49 and 50 items at £2, and run PIT again until the gate passes.
3. Compare with the answer, [`BulkDiscountAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/changedcode/answer/BulkDiscountAnswerTest.java),
   which PIT runs beside the weak test with:

```bash
./gradlew :lessons:coverage-of-changed-code:pitest -Pcode=answer   # the weak test and the answer: all 11 planted bugs caught, the gate passes
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/coverage-of-changed-code.html) (its
  source is [`media/coverage-of-changed-code.deck.html`](media/coverage-of-changed-code.deck.html)). Arrow keys move
  between slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **On old code, from the first change that comes with tests:** the gate is one every change can meet.
- **In pull requests:** gate the changed code; report on the whole module, if at all, without failing the build.
- **A change that edits an old class** mutates and counts all of it, old lines included. Pin that class down with
  [characterisation tests](../characterisation-tests/README.md) first, or read the summary for the changed lines only.
- **Changed lines rather than classes:** this lesson gates whole classes, which needs no extra tools.
  [diff-cover](https://github.com/Bachmann1234/diff_cover) (Python, Apache 2.0) compares JaCoCo's XML report with
  `git diff` and reports the changed lines' coverage.
- **Not on a module with flaky tests:** a test that fails at random catches planted bugs at random. Fix those first.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |
| PIT | 1.17 | the current version |

AssertJ runs on Java 8 as it is.

## Find out more

- [PIT](https://pitest.org/): "run it frequently against only the code that has been changed"
- [PIT's command line](https://pitest.org/quickstart/commandline/), and its `--excludedClasses` and `--excludedTestClasses`
- [diff-cover](https://github.com/Bachmann1234/diff_cover), coverage of changed lines from any XML coverage report
- Petrović, Fraser, Ivanković and Just, *Practical Mutation Testing at Scale: A view from Google* (IEEE Transactions
  on Software Engineering, 2021): mutating only the code changed in each code review
- [Mutation testing](../mutation-testing/README.md), the lesson this one builds on
- The toolkit's [mutation-testing technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/mutation-testing/technique.yaml):
  "high-risk files or code changed in a pull request only"
