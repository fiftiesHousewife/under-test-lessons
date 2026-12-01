# Narration: differential testing

One item per scene of [differential-testing.scenes](differential-testing.scenes). The intro and closing slides have
their own narration, in [differential-testing.slides.md](differential-testing.slides.md). Written to be spoken.

1. Here is the old postage calculator. It's risky to change, and its answers are the prices the business means to
   charge. First, it refuses a weight under 1 gram, or over 5 kilograms.
2. Then each if returns the price of one band, from 85 pence up to 100 grams, to 3 pounds 15 up to a kilogram. Up to
   500 grams, the price is 1 pound 95.
3. Above a kilogram, each extra half kilo adds 1 pound 20.
4. And here is the code under test, the rewrite. It reads its bands from a price list, typed in from the printed one.
   It finds the first band that the weight fits, and returns that band's price. So the rewrite is only as right as the
   list it reads.
5. Above the last band, it adds 1 pound 20 for each extra half kilo, the same as the old calculator.
6. These are the rewrite's own tests: 5 weights, one typical weight from each row of the price list. JUnit runs the
   test once for each weight.
7. Each run checks the rewrite's price against the one written beside the weight. [pause 600ms] None of them tries a
   weight between 451 and 500 grams.
8. The differential test needs nothing beyond JUnit. It's a parameterised test, which JUnit runs once for each row of
   a table. Here, there's one row for each band of the post office's price list, from 1 gram to 5 kilograms. Each row
   gives the band's lightest and heaviest weight.
9. Each run checks that its band has no weights where the two calculators disagree. The list of disagreements must be
   empty.
10. Next, the loop asks both calculators about every gram in the band. There are no expected prices to write: the old
    calculator is the reference.
11. The test keeps only the first weight of each stretch where the prices differ. It reports the stretch as one line,
    with the old price and the new. So 50 wrong weights read as one cause.
12. We run the tests against the rewrite as it is today. Every example passes. The comparison fails for one band, up to
    500 grams: 50 weights, from 451 grams to 500, where the rewrite charges 3 pounds 15, not 1 pound 95.
13. Here is why: in today's price list, the row for up to 500 grams says 450. We check the price list against the
    printed one, and run the same tests. [pause 1s] The rewrite agrees on every weight.
