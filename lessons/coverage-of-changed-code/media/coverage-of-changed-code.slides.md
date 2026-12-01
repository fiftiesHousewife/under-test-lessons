# Slides: coverage of changed code

Intro slides play before the terminal recording, closing slides after it. Each slide: a heading (intro: or closing:),
points shown on screen (a URL is drawn as a link and never spoken), and a Say: line, spoken and captioned.

Sources: pitest.org, its home page (run mutation testing "frequently against only the code that has been changed") and the
PIT's command-line options (--excludedClasses, --excludedTestClasses); github.com/Bachmann1234/diff_cover, its README (compares
an XML coverage report, including JaCoCo's, with the output of git diff, and reports the changed lines' coverage;
Python, Apache 2.0 licence); G. Petrović, G. Fraser, M. Ivanković and R. Just, "Practical Mutation Testing at Scale: A
view from Google", IEEE Transactions on Software Engineering, 2021 (mutation testing done incrementally, "mutating only
changed code during code review, rather than the entire code base"); Gradle's JaCoCo plugin documentation (the
jacoco plugin, its report and its coverage verification task, with line counters and minimums); jacoco.org (JaCoCo, a
Java code coverage library, Eclipse Public License); gradle-pitest-plugin.solidsoft.info (the info.solidsoft.pitest
plugin, its pitest task and its pitestVersion, junit5PluginVersion, targetClasses and outputFormats settings).

## intro: Coverage of changed code
- The problem: old code fails every coverage gate
- The fix: check only what the change touched
- The tools: JaCoCo and PIT
Picture: road
Say: Let's look at measuring tests against only the code a change touched, so old code with no tests doesn't block every
  change. The tools are JaCoCo and PIT. [pause 600ms] We'll see a coverage gate that every change fails. Then both tools
  check just the changed class instead, and the gate becomes one that every change can meet.

## intro: Our example: a shop's old pricing module
- Delivery charges, VAT and order totals, written long ago, with no tests
- The change: a bulk discount on one line of an order
- 10 or more of an item get 5% off, 50 or more get 10% off
Picture: basket
Say: Our example is an online shop's old pricing module. It works out delivery charges, VAT and order totals. It was
  written long ago, and it has no tests. The change adds a bulk discount on one line of an order. 10 or more of an item
  get 5 percent off that line. 50 or more get 10 percent off.

## intro: Why every change fails
- The usual gate asks for 80% of the module's lines to run
- The old classes have no tests, so it reaches 27%
- So the team turned the gate off, and nothing checks new code
Picture: magnifier
Say: So why does every change fail? [pause 1s] The usual coverage gate asks for 80 percent of the module's lines to
  run in the tests. The old classes have no tests, so the module reaches only 27 percent, however good the new code's
  tests are. No change can pass. So the team turned the gate off, and now nothing checks the new code either.

## intro: JaCoCo
- A library that records which lines the tests ran
- Gradle's JaCoCo plugin adds a report and a coverage gate
- The gate fails the build below a share of lines
Picture: coverage
Say: JaCoCo is a library that records which lines of the code the tests ran. Gradle has a JaCoCo plugin of its own. It
  adds a coverage report, and a coverage gate, which fails the build when too few lines ran. But a line that ran isn't
  a line that was checked.

## intro: PIT, and planted bugs
- PIT plants a small bug in the compiled code, then runs the tests
- A test fails: the bug is caught
- Every test passes: the bug survived
Picture: bug
Say: That's why PIT is here too, from the lesson on mutation testing. PIT plants one small bug at a time in the compiled
  code, such as greater than or equal to becoming just greater than. Then it runs the tests. If a test fails, the bug is
  caught. If every test passes, the bug survived, and the tests would miss a real mistake like it.

## intro: The whole-module gate
- It counts every class in the module
- The change's own class is fully run
- The old classes, never run, pull it down
Diagram: The whole-module gate
Say: Here's what the whole-module gate measures. Its frame holds every class in the module. The change's tests run every
  line of the new class. But the three old classes, outside the change, never run. They pull the module down, so the
  gate fails, whatever the change's tests do.

## intro: The changed-code gate
- It counts only the class the change touched
- JaCoCo asks for every one of its lines
- PIT plants its bugs in that class alone
Diagram: The changed-code gate
Say: The changed-code gate has a smaller frame: only the class the change touched. JaCoCo asks for every one of its
  lines to run. And PIT plants its bugs in that class alone, so the run stays quick. The old classes wait for tests of
  their own, but nothing new gets in without strong ones.

Include: how-we-build

## closing: When to use it
- On old code, from the first change that comes with tests
- In pull requests, gate only the change
- A change to an old class mutates all of it: pin it down with characterisation tests first
- Maven builds: PIT's scmMutationCoverage goal asks git itself
- Changed lines, not classes: diff-cover for coverage
Picture: map
Say: When should you check only the changed code? [pause 1600ms] On old code, from the first change that comes with
  tests. In pull requests, gate only the change. A change to an old class mutates the whole class, so pin that class
  down with characterisation tests first. On Maven, PIT's own goal, scm mutation coverage, asks git itself. And to check
  changed lines rather than whole classes, diff-cover reports their coverage.

## closing: Where it came from
- PIT's own advice: run mutation testing often, on only the code that changed
- Google mutation tests only the code changed in each code review
- Their paper, Practical Mutation Testing at Scale, was published in 2021
Picture: book
Say: PIT's own advice is to run mutation testing often, against only the code that has changed. Google works the same
  way. It mutation tests only the code changed in each code review, rather than the whole code base. Its paper,
  Practical Mutation Testing at Scale, was published in 2021.

## closing: Find out more
- https://pitest.org/quickstart/maven/ — PIT's Maven goals, scmMutationCoverage among them
- https://github.com/Bachmann1234/diff_cover — diff-cover, coverage of changed lines
- {lessons-repo}/tree/main/lessons/coverage-of-changed-code — run this lesson yourself: its test code and examples
- Exercise: write the one test that gets the gate to pass; the README has the steps and the answer
Picture: globe
Say: To find out more, start with PIT's Maven goals, which include one for changed code. The links on screen also take
  you to diff-cover, and to this lesson's test code and examples, to run yourself. And try the exercise in the README:
  write the one test that gets the gate to pass.
