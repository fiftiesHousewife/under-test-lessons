# Narration: property-based testing

One item per scene of [property-based-testing.scenes](property-based-testing.scenes). The intro and closing slides have
their own narration, in [property-based-testing.slides.md](property-based-testing.slides.md). Written to be spoken.

1. Step one. Add jetCheck to the version catalogue.
2. Step two. Add it as a test dependency of the lesson.
3. Step three. A switch in the test task chooses which splitter the tests run against.
4. Here is the code under test. Its first line gives everyone the bill divided by the number of people, in whole
   cents. Any cents that don't divide evenly are left over.
5. The next line adds the whole of that leftover to the first share. With one cent left over, that looks fair. With
   a bigger remainder, one person pays several cents more than the rest.
6. These are example tests. Each one checks a case its author thought of. The first splits 9 euros between 3, which
   divides evenly.
7. The other two split 1 euro between 3, and 1 euro and 1 cent between 2. Each leaves one cent over, never more, so
   the first person's extra cent looks fair, and they pass. No example has a bigger remainder.
8. Now, the property test. jetCheck builds each bill from simple pieces: up to 1,000 cents, and between 1 and 12
   people. Its random choices start from a seed, a starting number. A fixed seed makes it try the same hundred bills
   on every run.
9. It checks every bill against 3 rules, lower down. There must be one share per person. The shares must add up to
   the total. And no two shares may differ by more than a cent. None of them names a bill: they hold for every bill.
10. When a bill breaks a rule, jetCheck reports it. The test catches that report and fails. Its message names the
    bill, and the shares the splitter gave for it.
11. We run the tests. The examples pass, but the property fails, and jetCheck shrinks the failure to a small unfair
    bill. Three cents between four people gives the first person all three cents.
12. Next, the fair splitter, which hands out the leftover cents one each. We run the same tests. [pause 1s] Every
    property holds.
