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
12. A differential test works for a whole service too. Rather than every weight, we replay requests saved from the
    old service's traffic. Here are five of them, in a file beside the tests. They hold weights only, nothing about a
    customer. One is for 480 grams. And one is for 6 kilograms, which the service refuses.
13. Each build runs as a small web server, the one built into Java. It prices the parcel with its own calculator, and
    answers with a quote. [pause 600ms] Every quote gets a new random id. So two runs of the same build never give
    quite the same answer. [pause 600ms] A weight it refuses gets a 400, which means a bad request, with the reason.
14. The replay starts one build on a free port, inside the test. It sends that build every saved request, keeps each
    answer, and stops the build. Nothing goes to the real service.
15. The test replays the saved requests three times. Twice against the old build, and once against the rewrite.
16. Every answer has a new quote id. So comparing the answers as they are would report every request as different.
    [pause 600ms] That's why the old build runs twice. Any field that differs between its two runs is noise. Here,
    that's only the quote id, and the test checks it.
17. Then the test checks that no saved request gets a different answer from the rewrite, once the noise is left out.
18. For each request, the test lists the fields where the old and new answers differ. It takes the noise out of that
    list. Whatever is left is a real difference, reported with the request and both values.
19. We run the tests against the rewrite as it is today. Every example passes. The comparison fails for one band, up to
    500 grams: 50 weights, from 451 grams to 500, where the rewrite charges 3 pounds 15, not 1 pound 95.
    [pause 600ms] The replay fails too, for one saved request: 480 grams, with the same wrong price. The quote ids
    differ on every request, and the test leaves them out.
20. Here is why: in today's price list, the row for up to 500 grams says 450. We check the price list against the
    printed one, and run the same tests. [pause 1s] The rewrite agrees on every weight, and on every saved
    request.
