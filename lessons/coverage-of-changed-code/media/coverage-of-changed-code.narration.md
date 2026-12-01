# Narration: coverage of changed code

One item per scene of [coverage-of-changed-code.scenes](coverage-of-changed-code.scenes). The intro and closing slides
have their own narration, in [coverage-of-changed-code.slides.md](coverage-of-changed-code.slides.md). Written to be
spoken: short sentences, no commands read aloud.

1. Step one. The version catalogue holds JaCoCo's version, then PIT's, and PIT's support for JUnit 5. Below them is the
   Gradle PIT plugin: its version, and its id in the plugins section.
2. Step two. The plugins, in your own build. JaCoCo's plugin comes with Gradle. The Gradle PIT plugin adds a task
   called pit test. Its settings give PIT's version, and its support for JUnit 5. The target classes setting points PIT
   at the changed classes only. And PIT writes an XML report, for a gate to read.
3. First, the problem, live. We turn the team's old coverage gate back on: every class in the module, and 80 percent of
   the lines. The change's tests run, and pass. Every line of the new class runs. But the old classes never run, so the
   module reaches 27 percent, and the gate fails the build.
4. Step three. What changed. The build asks git which Java files the branch changed, compared with the main branch.
   This lesson's own history holds no such change, so the lesson names the example's change itself: one class, the
   bulk discount.
5. Step four. PIT plants its bugs only in the changed classes, and leaves every other class alone. In your own build,
   the target classes setting does this. The lesson's build passes PIT the same list another way: every other class,
   as a class to leave out. Every test in the module may still run against the changed class.
6. Step five. A gate runs after PIT. It reads PIT's report, and fails the build if any planted bug in the changed
   classes survived. PIT never plants bugs in the old classes, so their missing tests can't fail it. It's a gate every
   change can meet, however old the code around it.
7. Step six. The coverage gate now counts only the changed classes, and asks for every one of their lines to run. We
   run it with the same tests. [pause 1s] This time, the gate passes.
8. Here is the change. The percent off method takes how many of one item are on the line. 50 or more get 10 percent
   off. 10 or more get 5 percent. Fewer get nothing. [pause 600ms] Each boundary is one comparison, so a slip of one
   item at either boundary changes the discount.
9. Below it, the line total method multiplies the unit price, in pence, by the quantity. Then it takes off the
   discount, rounded down to a whole penny.
10. Next, the change's weak test. The first check buys 3 items, and asks only that the price is positive.
11. The other two buy 20 and 60 items, far from either boundary. They check only that the price is lower than the
    full price. [pause 600ms] Together, the three run every new line, so the changed code's line coverage is 100
    percent. But they check nothing exact.
12. We run PIT with the weak test. Every line it reports is in the bulk discount class. The old classes are left
    alone, so the run stays quick. Line coverage is 100 percent, but 5 of the 11 planted bugs survive, so the gate
    fails the build. Look at line 17. When greater than or equal to 10 [pause 300ms] becomes just greater than 10, a
    line of exactly 10 items loses its discount. No test buys exactly 10 items, so every test still passes.
13. The strong test does more. It checks the percent off on both sides of each boundary: 9 and 10 items, 49 and 50. A
    slip at either boundary changes one of these answers.
14. It also checks exact prices. 10 items at 1 pound 99 come to 18 pounds 91, with the half penny of discount rounded
    down. A strong test fails when the code is wrong. A weak test passes anyway.
15. Last, we run PIT with the strong test. Line coverage is the same, 100 percent, and the test catches all 11 planted
    bugs, so the gate passes. [pause 1s] The old code waits for its own tests, but nothing new gets in without strong
    ones.
