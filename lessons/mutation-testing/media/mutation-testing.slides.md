# Slides: mutation testing

Intro slides play before the terminal recording, closing slides after it. Each slide: a heading (intro: or closing:),
points shown on screen (a URL is drawn as a link and never spoken), and a Say: line, spoken and captioned.

Sources: pitest.org (its home page, FAQ and basic concepts pages, for how PIT works, its first release in 2011, its
original name and Henry Coles's part); R. A. DeMillo, R. J. Lipton and F. G. Sayward, "Hints on Test Data Selection:
Help for the Practicing Programmer", IEEE Computer, 1978; Y. Jia and M. Harman, "An Analysis and Survey of the
Development of Mutation Testing", IEEE Transactions on Software Engineering, 2011 (the idea traced to Richard Lipton's
1971 student paper); gradle-pitest-plugin.solidsoft.info (the info.solidsoft.pitest plugin, its pitest task and its
pitestVersion, junit5PluginVersion, targetClasses and outputFormats settings).

## intro: Mutation testing
- The problem: every line runs, and most bugs slip through
- The fix: plant bugs, count the catches
- The tool: PIT
Picture: road
Say: This lesson covers mutation testing, with PIT: a way to measure whether your tests would catch a bug, not just
  whether they ran each line. We'll see tests that run every line and still miss most bugs, and how PIT plants small
  bugs and counts the ones caught.

## intro: Our example: a shop's discount rules
- Orders of £50 or more get 5% off
- Orders of £100 or more get 10% off
- Loyal customers get 2% more on top
Picture: basket
Say: Our example is a small piece of code from an online shop. It works out the discount on an order. Orders of 50
  pounds or more get 5 percent off. Orders of 100 pounds or more get 10 percent off. And loyal customers get 2 percent
  more on top.

## intro: What line coverage measures
- Which lines of the code the tests ran
- Here, every line: 100%
- Never whether a test checked the answer
Diagram: Line coverage
Say: The calculator's tests run every line of it, so line coverage is 100 percent. But look at what line coverage
  measures. Its frame is the code: which lines ran. It never asks whether a test checked the answer. A test that checks
  nothing at all still counts. So a mistake at 50 pounds exactly can pass every test.

## intro: How PIT works
- It changes the compiled code in one small way: a planted bug
- It runs the tests that reach that line
- A test fails: caught. Every test passes: the bug survived
Diagram: Mutation testing
Say: PIT turns the question round. It judges the tests, not the code. PIT changes the compiled calculator in one small
  way, such as greater than or equal to becoming just greater than. Each change is a mutation, a planted bug. Then it
  runs the tests that reach that line. If a test fails, it caught the bug. If every test passes, the bug survived.
  Then PIT puts the code back, and plants the next one.

Include: how-we-build

## closing: When to use PIT
- In discovery: measure how far the existing tests can be trusted
- Then strengthen the tests in key code until PIT catches the planted bugs
- In pull requests: report surviving bugs on changed code, without failing the build at first
Picture: map
Say: When should you use PIT? [pause 1600ms] First, in discovery, when you are judging how far the existing tests can be
  trusted. Coverage tells you what ran. PIT tells you what was checked. Then, strengthen the tests in the code that
  matters most, until PIT catches the planted bugs there. Later, run it on each pull request, and report the bugs that
  survive in the changed code, without failing the build at first.

## closing: Where PIT came from
- The idea goes back to a student paper by Richard Lipton in 1971, and a 1978 paper made it widely known
- PIT is largely the work of Henry Coles, in Edinburgh, with many contributors
- First released in 2011
- The name first stood for Parallel Isolated Test
Picture: book
Say: The idea of mutation testing goes back to a student paper by Richard Lipton in 1971, and a 1978 paper by DeMillo,
  Lipton and Sayward made it widely known. PIT itself is largely the work of Henry Coles, in Edinburgh, with help from
  many contributors. It was first released in 2011. It began as a tool to run tests in parallel and in isolation, so the
  name first stood for Parallel Isolated Test. Now, it just stands for PIT.

## closing: Find out more
- https://pitest.org — PIT's website, quick start and FAQ
- https://pitest.org/quickstart/commandline/ — PIT's command line, and its options
- https://doi.org/10.1109/C-M.1978.218136 — the 1978 paper that made it widely known
- {lessons-repo}/tree/main/lessons/mutation-testing — run this lesson yourself: its test code and examples
- Exercise: write the one test that catches the missed bug on line 25; the README has the steps and the answer
Picture: globe
Say: To find out more, start with PIT's website, and its command-line options. The links on screen also take you to the
  paper that made it widely known, and to this lesson's test code and examples, so you can run them yourself. And try
  the exercise in the README: write the one test that catches the missed bug on line 25.
