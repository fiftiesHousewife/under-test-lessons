# Narration: feature flags

One item per scene of [feature-flags.scenes](feature-flags.scenes). The intro and closing slides have their own
narration, in [feature-flags.slides.md](feature-flags.slides.md). Written to be spoken.

1. Step one. Add the OpenFeature software development kit to the version catalogue. OpenFeature's classes carry
   SpotBugs annotations, so the catalogue holds those too.
2. Step two. Add it to the lesson. The code itself asks the flag, so it is an ordinary dependency, not just a test one.
   The annotations are needed only to compile.
3. The checkout asks a feature flag which rules to use. A feature flag is a setting, read while the code runs. Ours is
   called new shipping. On the highlighted line, the checkout asks an OpenFeature client for its value, and gives a
   default: off. So the flag stays off until the shop switches it on.
4. The next line uses the answer. With the flag on, the checkout charges by the new rules. With it off, by the old
   ones, which customers get today.
5. Here is the code under test, today's new shipping rules, waiting behind the flag. The threshold for free delivery
   now has a name, and a value: 50. That's 50 euros.
6. The rules compare the basket with the threshold. Below it, delivery costs 3 euros 99. At or above it, delivery is
   free. [pause 1s] But the basket arrives in cents. So the code compares cents with euros, and almost every basket
   ships free.
7. These are tests that never set the flag. Their checkout has no flag anywhere, so it reads the default, and the
   default is off.
8. Then come the checks. A basket of 20 euros must pay 3 euros 99, and a basket of 60 euros must pay nothing. Good
   checks. But they only ever run the old rules. The new rules wait, untested, for the day the shop switches them on
   in production.
9. Next, tests that run both ways. JUnit runs the same test twice, with the flag off, and then on. Each time, it
   builds a checkout with the flag set that way.
10. The checks are the ones the default tests make. Both times, a basket of 20 euros must pay 3 euros 99, and a basket
    of 60 euros must pay nothing. Until the old rules are removed, both ways must agree.
11. The test helper builds the flag itself. It has two values, on and off, and the test chooses which one it gives.
12. From there, the flag goes to OpenFeature's in-memory provider, which keeps flags in memory. In production, a
    flag service answers instead. Then the helper gives the checkout a client that reads from that provider.
13. We run the tests against today's new rules. The default tests pass. With the flag on, the test expected the basket
    of 20 euros to pay 399 cents for delivery, and it paid nothing. The threshold is 50 euros, but it's compared with
    cents.
14. Now the new rules, comparing cents with cents. We run the same tests. [pause 1s] Both ways agree.
