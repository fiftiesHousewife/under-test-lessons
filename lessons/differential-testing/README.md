# Differential testing

**Run the old code and its rewrite on the same inputs, and compare every answer.**

A rewrite must keep every answer customers rely on. Tests written for the rewrite only check the cases their authors thought
of, but the old code already knows every answer. A differential test asks both versions about every input, in a range,
recorded from production or generated, and lists where they disagree. There are no expected values to write.

## Run the example

```bash
./gradlew :lessons:differential-testing:test -Pcode=today   # the rewrite as typed today: 2 of 18 tests fail, the band up to 500 g and the saved request for 480 g
./gradlew :lessons:differential-testing:test                # the corrected rewrite: all 19 pass, it agrees on every weight and every saved request
```

The example prices parcels by weight.
[`LegacyPostage`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/differential/legacy/LegacyPostage.java)
is the old chain of ifs; [`RewrittenPostage`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/differential/rewrite/RewrittenPostage.java)
reads a [price list](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/differential/rewrite/PriceList.java)
with one row mistyped.

- [`RewriteExamplesTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/differential/RewriteExamplesTest.java)
  is the "before": one typical weight per row, all passing.
- [`OldAndNewAgreeTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/differential/OldAndNewAgreeTest.java)
  is the "after": a parameterised test with one row per band of the post office's price list, comparing old and new
  on every weight in the band, with differences grouped into runs. A failure names its band.
- [`SavedRequestsAgreeTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/differential/SavedRequestsAgreeTest.java)
  does the same for a whole service, offline: it replays [requests saved from the old service's traffic](example/src/test/resources/saved-requests.http)
  against two running builds of [the postage service](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/differential/PostageServer.java),
  the old and the rewrite, each started inside the test on a free port. Every quote gets a new id, so no two answers
  are quite the same: the test replays against the old build twice first, and whatever differs between those two
  runs is noise, left out when the old answers are compared with the new. What is left is a real difference: today,
  the 480 g request priced at 315p, not 195p.

## Exercise

`OldAndNewAgreeTest` compares prices from 1 g to 5 kg. But customers also rely on what the old calculator refuses: a
differential test compares failures as well as answers.

1. Add a test class beside [`OldAndNewAgreeTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/differential/OldAndNewAgreeTest.java) that asks both versions about weights
   outside the range: -1 g, 0 g, 5001 g and 10000 g.
2. Turn each answer into text, the price or "refused" with the error's message, and check the two lists are the same.
3. Compare with the answer, [`RefusalsAgreeAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/differential/answer/RefusalsAgreeAnswerTest.java), which runs against
   the rewrite as typed today with:

```bash
./gradlew :lessons:differential-testing:test -Pcode=answer   # the rewrite as typed today: 2 of 19 tests fail, the band up to 500 g and the saved request for 480 g; the refusals agree
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/differential-testing.html) (its source is [`media/differential-testing.deck.html`](media/differential-testing.deck.html)). Arrow keys
  move between slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **Whenever old code is rewritten,** moved to a new platform, or upgraded.
- **Keep the old version in the tests** until the new one agrees everywhere; then remove both together.
- **For whole services,** replay saved requests against both builds offline, as `SavedRequestsAgreeTest` does and
  the toolkit's decision guide on [replaying saved requests offline](https://github.com/fiftiesHousewife/under-test/blob/main/decision-guides/0066-differential-tests-replay-saved-requests-offline-and-live-comparison-runs-only-on-read-only-traffic.md)
  asks, with a second run of the old build to find the noise. Mask personal data before saving a request. Where the
  service calls others, WireMock recordings stand in for them during the replay, or Keploy records and replays both.
  Not Diffy: it is archived, and its only fork has a non-commercial licence.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |

AssertJ runs on Java 8 as it is.

## Find out more

- William McKeeman, *Differential Testing for Software* (Digital Technical Journal, 1998)
- The toolkit's [differential-testing technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/differential-testing/technique.yaml)
