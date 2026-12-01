# Narration: metamorphic tests

One item per scene of [metamorphic-tests.scenes](metamorphic-tests.scenes). The intro and closing slides have their
own narration, in [metamorphic-tests.slides.md](metamorphic-tests.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Metamorphic tests are plain JUnit tests, so
   there is nothing more to add.
3. Now the code under test, so we know what the tests will check. This is today's pricing. [pause 600ms] The
   highlighted line adds up the basket first. If it comes to 10,000 yen or more, the discount applies.
4. Then it goes through the lines one at a time. With the discount, each line gets 20 percent off, rounded down to
   the yen. The lines are added up. [pause 600ms] Nothing stops the discount taking a basket below 10,000 yen. So a
   basket that only just reaches it can cost less than a smaller basket that doesn't.
5. Next, the example tests the code has now. They show what tests with known answers can do, and where they stop.
   [pause 600ms] An empty basket costs nothing. Two bags of rice and a green tea cost 7,240 yen.
6. Five bags of rice, 14,900 yen before the discount, cost 11,920 after it. [pause 600ms] A developer worked out each
   total by hand. There's none near 10,000 yen, because the right answer there isn't known.
7. A relation must hold for every basket, so we need a lot of baskets to try it on. Here are the shop's 5 products,
   with their prices.
8. The loop makes every mix of up to 4 of each: 3,125 baskets, from the empty one upwards. There are no random
   numbers, so every run checks the same baskets, and a failure always names the same one.
9. And these are the metamorphic tests: one relation each, and no expected totals at all. [pause 600ms] The first
   goes through every basket. For each of the 5 products, it prices the basket, then the same basket with one more of
   that product.
10. If the bigger basket ever costs less, the test records it. At the end, the list of broken baskets must be empty.
    When it isn't, the failure shows the first basket, and says how many broke the relation.
11. The second test prices every basket as listed, and again with its lines reversed. The two totals must be the same.
    It fails the same way, on the first basket that breaks its relation.
12. We run the tests on today's pricing. [pause 1s] The example tests pass, and so does the order of the lines.
    [pause 600ms] But one more item cost less, 501 times. The first: three bags of rice cost 8,940 yen. Add a green
    tea, and the basket reaches the discount. It costs 8,176 yen, less than the rice alone. [pause 600ms] No example
    test could have caught it, because no example sits near 10,000 yen.
13. Here is the fixed pricing. The shop chose a rule that keeps both relations. A basket under 10,000 yen costs the
    sum of its prices, as before.
14. A bigger one gets 20 percent off the whole basket, worked out once. But the discount never takes the total below
    10,000 yen. We run the tests again. [pause 1s] Both relations hold on every basket, and the example tests still
    pass.
