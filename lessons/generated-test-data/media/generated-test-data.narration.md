# Narration: generated test data

One item per scene of [generated-test-data.scenes](generated-test-data.scenes). The intro and closing slides have
their own narration, in [generated-test-data.slides.md](generated-test-data.slides.md). Written to be spoken.

1. Step one. Add Instancio's JUnit library to the version catalogue, so its version sits with every other.
2. Step two. Add it to the tests. It brings Instancio itself, and the JUnit extension that reports the seed of a test
   that fails.
3. Step three. Instancio writes its list of failed tests and their seeds to the log, as a warning. Our logging
   settings keep that one warning, and send it to the screen.
4. Step four. A line in the build file shows what the tests print. Without these two steps, the seed would be in the
   test report only.
5. Before any test, here is the data the tests build. An order has a customer, and an address to deliver to.
   [pause 600ms] The customer has an address of their own, where the bills go. So every order holds two addresses,
   each with six fields. [pause 600ms] Usually they're the same. Not always.
6. Now the code under test, so we know what the tests check. It starts from the rates, and they're simple. Within
   Australia, delivery is 9 Australian dollars 95, and free from 100 dollars. Anywhere else, it's 29 dollars 95.
7. Today's dispatch looks up the country, then the rate. But look at where it takes the country from. [pause 300ms]
   The customer's billing address, not the delivery address.
8. On to the hand-built tests. Each one starts by typing out a whole address, field by field. [pause 600ms] Look at
   the second address line. It's empty, in every test.
9. Then each test builds a customer, billed at that address. And it builds an order, delivered to the very same
   address. [pause 600ms] So the two addresses are always equal, and no test can tell which one the code reads.
10. Only then does each test check one charge. The set-up is longer than the check, and it hides an assumption.
    [pause 600ms] The bug is in today's dispatch. The set-up is why these tests pass anyway.
11. And these are the same tests with Instancio. The extension at the top reports the seed of any test that fails.
    The seed sets Instancio's random choices, so a failed test can get the very same data again.
12. Next comes a selector. It picks one field: the country, but only inside the delivery address. The billing
    address has a country too, and the selector leaves it alone.
13. Each test sets the delivery country, and the value of the goods where the rate depends on it. Nothing else.
    [pause 600ms] Instancio fills in every other field, the billing address too, with new values on every run. Then
    each test checks the charge, as before.
14. We run every test on today's dispatch. [pause 1s] The four hand-built tests pass. All three Instancio tests fail.
    An order going to Australia was charged 29 dollars 95, the overseas rate. [pause 600ms] The message shows the order
    Instancio made. Every text field holds random letters, except the delivery country, Australia, and the value of the
    goods. The billing country is random, so today's code charged it as overseas. And the order going to New Zealand,
    billed in Australia, got the home rate. [pause 600ms] At the end, Instancio
    lists each failed test with its seed, written as an annotation. Put that annotation on the test, and it gets
    exactly the same order on every run.
15. Here is the fixed dispatch. It takes the country from the address the parcel goes to. We run the same tests again.
    [pause 1s] All eight pass, the hand-built ones and Instancio's, each with new values on this run.
16. One more gain. Say the shop adds a field to the order: a note for the courier. [pause 600ms] No hand-built test
    sets it, so in every one of them it's empty, and no test ever tries a note. [pause 600ms] The Instancio tests need
    no change at all. Each fills the new field with a new value, every time it runs.
