# Formal verification

**Prove that one small function meets its written contract for every possible input, with a verifier that reads the
real Java, and learn why a proof is only as good as the assumptions behind it.**

A test tries the inputs someone chose. A proof covers all of them: every array, every number, every path through the
code. Formal verification writes down what a method needs and what it guarantees, a contract, and has a program, a
verifier, prove that the code keeps it. It is the last lesson of the series, and the one furthest from everyday work:
an interesting area, with tools a Java team can fetch from Maven Central today, that isn't ready for most teams yet.
The lesson says why, as well as how. [KeY](https://www.key-project.org/), a verifier for Java developed for over
twenty years at the Karlsruhe Institute of Technology, TU Darmstadt and Chalmers (GPL-2.0), reads contracts written in
the Java Modeling Language, JML, as comments in the source, and proves them. Since version 3.0 it is on Maven Central,
and here it runs headless, without its windows, from a JUnit test.

## Run the example

```bash
./gradlew :lessons:formal-verification:test -Pcode=today --tests DefaultRulesProofTest   # KeY's default rules: today's binary search is proved, and the proof is wrong
./gradlew :lessons:formal-verification:test -Pcode=today --tests JavaRulesProofTest      # Java's rules for int: the proof of today's midpoint stays open
./gradlew :lessons:formal-verification:test -Pcode=today --tests MidpointTest            # a plain test of two large indexes: today's midpoint is negative
./gradlew :lessons:formal-verification:test                                              # the fix: all 8 tests pass, both proofs closed
```

The example is an old shared library's binary search: give it an array of numbers sorted from smallest to largest,
such as order numbers, and a number to look for, and it says where the number is, or -1 if it isn't there. It looks at
the middle of the part still to search, and keeps only the half that can hold the number, until it finds it or nothing
is left. The middle, the midpoint, is where today's code goes wrong.

- [`TodaysBinarySearch`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/verification/today/TodaysBinarySearch.java)
  is today's code, written as the JDK's own `Arrays.binarySearch` was until 2006: its midpoint is `(low + high) / 2`.
  When low and high are both large, over about a billion each, their sum goes past the largest `int`, 2,147,483,647,
  and Java wraps it round to a negative number. Joshua Bloch, who wrote the JDK's version, described the bug in
  ["Extra, Extra - Read All About It: Nearly All Binary Searches and Mergesorts are Broken"](https://research.google/blog/extra-extra-read-all-about-it-nearly-all-binary-searches-and-mergesorts-are-broken/)
  (2 June 2006). The same code is in Jon Bentley's *Programming Pearls* (1986), where it was proved correct, on
  paper, by the rules of mathematics, in which numbers never overflow.
- Its contract is in JML comments above each method: what it requires (a sorted array that isn't null; low and high
  in order), what it ensures (the index holds the number, or -1 when no element does), and that it changes nothing.
  The loop has its loop invariants: low stays between 0 and one past high, every number before low is smaller than
  the one sought, and every number after high is larger.
- [`BinarySearchExamplesTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/BinarySearchExamplesTest.java)
  is the ordinary example tests: small arrays, so they pass on both versions.
- [`DefaultRulesProofTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/DefaultRulesProofTest.java)
  is the "before": KeY proves every contract with its default settings. By default KeY treats an `int` as a
  mathematical whole number that never overflows (its `intRules:arithmeticSemanticsIgnoringOF` setting), so it proves
  today's code. The proof is right about the mathematics, and wrong about Java.
- [`JavaRulesProofTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/JavaRulesProofTest.java)
  is the "after": the same proof with Java's own rules for `int` (`intRules:javaSemantics`). The proof of today's
  midpoint stays open. The search itself is still proved: KeY proves each method on its own, and trusts the
  contracts of the methods it calls, so the search's proof holds as long as the midpoint keeps its contract.
- [`MidpointTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/MidpointTest.java)
  makes the open proof concrete. An open proof says only that KeY couldn't finish. It gives no failing input. The test
  asks for the midpoint of 1,200,000,000 and 1,500,000,000, two indexes into an array of a billion and a half numbers,
  without making the array, and today's code answers -797,483,648.
- [`FixedBinarySearch`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/verification/fixed/FixedBinarySearch.java)
  is the fix, one of the two Bloch gave: `low + (high - low) / 2`, half the distance added on to low, which never
  goes past high. KeY proves every contract of it with Java's rules: for every sorted array and every number.

[`KeyProofs`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/KeyProofs.java) runs
KeY as KeY's own published example program does: it loads the lesson's source folder, sets the rules for `int`,
creates a proof for each contract of the class, runs KeY's automatic prover with a limit of 10,000 steps, and names
each method whose proof is still open. Each proof takes a few seconds, and a run of the tests about 15 to 25 seconds
with Gradle. Every switch value was run three times for this lesson, with the same results each time.

[The build](example/build.gradle.kts) passes KeY two settings: where the source is (KeY reads Java source, not
classes) and `key.home`, which moves KeY's settings folder from the home folder into the build directory. KeY's
POMs list JUnit, AssertJ, Logback and Jackson as compile dependencies of `key.util`, but Gradle reads KeY's module
metadata instead, where they belong only to KeY's test fixtures, so a Gradle build needs no exclusions. A Maven build
would need to exclude them, because they would clash with the versions the project chooses.

## Exercise

A failed proof in KeY says "still open", not why. A solver can say why, by finding the inputs that break a formula.
Princess is such a solver, written in Scala, with no native code, driven from Java through
[JavaSMT](https://github.com/sosy-lab/java-smt). Both are on Maven Central.

1. In a new test, write today's midpoint as a formula on 32-bit numbers with JavaSMT's bitvector formulas: add low
   and high, then divide by two, signed.
2. Ask Princess for low and high, neither negative and low no more than high, whose midpoint is not between them.
3. Give the indexes it finds to today's midpoint, and check the answer lies between them.

The answer,
[`MidpointCounterexampleAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/answer/MidpointCounterexampleAnswerTest.java),
with [`MidpointSolver`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/answer/MidpointSolver.java)
and [`MidpointFormula`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/verification/answer/MidpointFormula.java),
also asks about the fix's formula, which has no such indexes at all:

```bash
./gradlew :lessons:formal-verification:test -Pcode=answer   # Princess finds low and high of 2,147,483,647, where today's midpoint is -1; the fixed formula has no counterexample
```

The formula is written by hand, from reading the Java. If it were written wrongly, Princess would answer for the wrong
code. That is the gap between a model and the code, which KeY doesn't have, because it reads the Java itself.

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/formal-verification.html) (its source
  is [`media/formal-verification.deck.html`](media/formal-verification.deck.html)). Arrow keys move between slides, N
  shows the speaker notes, and printing gives one slide per page.

## The landscape today

What a Java team can use, and what each proves. "On Maven Central" matters inside a company, where libraries come
through a repository manager and native installs are rarely allowed.

| Tool | What it proves | Reads the real Java? | On Maven Central? |
|---|---|---|---|
| [KeY](https://www.key-project.org/) 3.0 | A method meets its JML contract, for every input | Yes, a subset of sequential Java | Yes, since July 2026 (GPL-2.0) |
| [JavaSMT](https://github.com/sosy-lab/java-smt) with Princess or Z3 | A formula written by hand in Java code, for every input | No: a model of the code | Yes; Princess is pure Java and Scala, Z3 needs native libraries |
| [The Checker Framework](https://checkerframework.org/) | One kind of error is absent from a whole codebase: null dereferences, bad indexes, resource leaks | Yes, as a compiler plug-in | Yes |
| [OpenJML](https://www.openjml.org/) | A method meets its JML contract, automatically | Yes | No: downloads from GitHub, its own compiler |
| [TLA+](https://lamport.azurewebsites.net/tla/tla.html) | A design of a system, explored exhaustively | No: a model of the design | No: snapshots only |
| [Dafny](https://dafny.org/) | Code written in Dafny, then compiled to Java | No: a rewrite in another language | Only its runtime; the verifier needs .NET |
| [JBMC](https://www.cprover.org/jbmc/) | Java bytecode, up to a bound | Yes | No: a native program |

What formal verification can and can't do for a Java team today:

- **It proves the code against the contract you wrote, under the model of Java the tool assumes.** A wrong or weak
  contract is proved just as happily, and KeY's default rules for `int` proved a real bug here.
- **It reads a subset of Java.** KeY 3.0 is for sequential code: not threads, reflection or most of the JDK's library,
  whose methods need contracts of their own. In the review behind this lesson, it rejected generics and couldn't
  resolve `java.util.function`, while records and `var` loaded.
- **It takes expert effort.** Contracts and loop invariants are hard to write, and a proof that stays open says
  "still open", not where the problem is: finding that out means KeY's interactive prover, with its windows.
- **Much industrial use proves a model, not the Java.** AWS has used TLA+ on the designs of systems such as DynamoDB
  since 2011, and the P language since 2019, and rewrote a Java authorization engine in Dafny rather than prove the
  Java. A model can be right while the code is wrong.

## When to use it

- **Rarely, and small:** one short, pure function whose mistakes are expensive and hard to find by testing: money
  arithmetic, a security check, a core algorithm such as a search, a sort or a parser's bounds.
- **Reach for the cheaper techniques first.** [Property-based tests](../property-based-testing/README.md) and
  [metamorphic tests](../metamorphic-tests/README.md) try thousands of inputs, and would very likely find this
  overflow with large numbers. Type checkers such as the Checker Framework or NullAway prove one kind of error absent
  from a whole codebase, cheaply, every build.
- **Choose the rules deliberately.** Turn on Java's integer rules, read what the contract really says, and treat a
  closed proof as "correct under these assumptions", never as "correct".
- **Keep it in the build** once it's written, as this lesson does: a JUnit test that fails when a change breaks a
  proof, so the proof can't go stale.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). KeY 3.0 needs
Java 21 to run, but it reads source code, so the code it proves can be older: what matters is that the tests run on
Java 21 or later. A codebase built with Java 8 or 11 can keep its own compiler and run a separate verification build
on a newer JDK.

| Library | On Java 8 | On Java 11 |
|---|---|---|
| KeY | none on Maven Central (2.12.3, the last before 3.0, needs Java 17) | none on Maven Central |
| JavaSMT | 3.3.0 | 6.0.0 |

Before 2.12, KeY was published only as downloads from its website. The JML contracts themselves are comments, so
they stay in the source whatever Java compiles it.

## Find out more

- [KeY](https://www.key-project.org/), its [3.0 release notes](https://github.com/KeYProject/key/releases/tag/KeY-3.0.0)
  and its [source](https://github.com/KeYProject/key)
- Wolfgang Ahrendt, Bernhard Beckert, Richard Bubel, Reiner Hähnle, Peter H. Schmitt and Mattias Ulbrich (editors),
  *Deductive Software Verification: The KeY Book* (Springer, 2016)
- The [Java Modeling Language](https://www.cs.ucf.edu/~leavens/JML/index.shtml)
- Joshua Bloch, ["Extra, Extra - Read All About It: Nearly All Binary Searches and Mergesorts are Broken"](https://research.google/blog/extra-extra-read-all-about-it-nearly-all-binary-searches-and-mergesorts-are-broken/)
  (2006)
- Stijn de Gouw, Jurriaan Rot, Frank S. de Boer, Richard Bubel and Reiner Hähnle,
  ["OpenJDK's Java.utils.Collection.sort() Is Broken: The Good, the Bad and the Worst Case"](https://doi.org/10.1007/978-3-319-21690-4_16),
  CAV 2015: KeY finds and proves a fix for a bug in the JDK's TimSort
- Chris Newcombe, Tim Rath, Fan Zhang, Bogdan Munteanu, Marc Brooker and Michael Deardeuff,
  ["How Amazon Web Services Uses Formal Methods"](https://cacm.acm.org/research/how-amazon-web-services-uses-formal-methods/),
  *Communications of the ACM* 58(4), 2015; Marc Brooker and Ankush Desai,
  ["Systems Correctness Practices at Amazon Web Services"](https://doi.org/10.1145/3729175), *Communications of the
  ACM* 68(6), 2025
- Aleks Chakarov and others, ["Formally Verified Cloud-Scale Authorization"](https://conf.researchr.org/details/icse-2025/icse-2025-research-track/119/Formally-Verified-Cloud-Scale-Authorization),
  ICSE 2025
- Robert W. Floyd, "Assigning Meanings to Programs" (1967); C. A. R. Hoare,
  ["An Axiomatic Basis for Computer Programming"](https://doi.org/10.1145/363235.363259), *Communications of the ACM*
  12(10), 1969
- The toolkit's [property-based testing technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/property-based-testing/technique.yaml),
  the nearest to formal verification, which the toolkit has no technique for: a property of every input, here proved
  rather than sampled
