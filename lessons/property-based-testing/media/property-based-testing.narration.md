# Narration: property-based testing

One item per scene of [property-based-testing.scenes](property-based-testing.scenes). The intro and closing slides have
their own narration, in [property-based-testing.slides.md](property-based-testing.slides.md). Written to be spoken.

1. Step one. Add jetCheck to the version catalogue.
2. Step two. Add it as a test dependency of the lesson.
3. Step three. A switch in the test task chooses which splitter the tests run against.
4. Here is the code under test. It gives everyone the bill divided by the number of people, in whole cents. Then it
   adds the whole remainder to the first share. With a bigger remainder, one person pays several cents more than the
   rest.
5. These are example tests. Each one checks a case its author thought of: 9 euros between 3, 1 euro between 3, and
   1 euro and 1 cent between 2. Each leaves at most a cent over, so they pass.
6. Now, the property test. jetCheck builds each bill from simple pieces: up to 1,000 cents, and between 1 and 12
   people. Its random choices start from a seed, a starting number. A fixed seed makes it try the same hundred bills
   on every run. It checks every bill against 3 rules, lower down. There must be one share per person, the shares must
   add up to the total, and no two shares may differ by more than a cent.
7. We run the tests. The examples pass, but the property fails, and jetCheck shrinks the failure to a small unfair
   bill. Three cents between four people gives the first person all three cents.
8. Now the fair splitter, which hands out the leftover cents one each. We run the same tests. [pause 1s] Every
   property holds.
