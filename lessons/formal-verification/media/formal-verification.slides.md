# Slides: formal verification

Sources: KeY's website, key-project.org (started in November 1998 at the University of Karlsruhe, now a joint project
of the Karlsruhe Institute of Technology, Chalmers University of Technology and TU Darmstadt), its 3.0 announcement
(23 July 2026: based on JavaParser, records and text blocks supported) and its 3.0.0 release notes on GitHub (Java 21
as the release version, artifacts on Maven Central); Maven Central (org.key-project:key.core 3.0.0, July 2026,
GPL-2.0, and 2.12.0 to 2.12.3, built for Java 17; org.sosy-lab:java-smt 7.0.0, November 2026, Apache 2.0;
io.github.uuverifiers:princess_2.13, BSD-3-Clause; org.sosy-lab:javasmt-solver-z3, with native libraries;
org.checkerframework:checker 4.4.0, November 2026; org.dafny:DafnyRuntime, the runtime only; nothing for OpenJML, the
TLA+ tools or Z3's own Java bindings); OpenJML's releases on GitHub (zips per operating system); the TLA+ tools'
README (snapshots in Sonatype's snapshot repository); JBMC at cprover.org (a native program); Dafny's releases (.NET);
the Checker Framework manual (the Index Checker does not check for arithmetic overflow); the JML home page at
cs.ucf.edu/~leavens/JML (a behavioural interface specification language for Java, written as comments); Joshua Bloch,
"Extra, Extra - Read All About It: Nearly All Binary Searches and Mergesorts are Broken", Google Research blog, 2 June
2006 (the bug in java.util.Arrays.binarySearch for about nine years, the fixes low + ((high - low) / 2) and (low +
high) >>> 1, the same code in Jon Bentley's Programming Pearls, 1986, proved correct there); Stijn de Gouw, Jurriaan
Rot, Frank S. de Boer, Richard Bubel and Reiner Hähnle, "OpenJDK's Java.utils.Collection.sort() Is Broken: The Good,
the Bad and the Worst Case", CAV 2015, LNCS 9206 (KeY used to find the bug in TimSort and verify a fix), and CWI's
news item of 23 February 2015 (the bug report "TimSort fails with ArrayIndexOutOfBoundsException on worst case long
arrays"; the earlier fix was wrong; the improved version accepted); Chris Newcombe, Tim Rath, Fan Zhang, Bogdan
Munteanu, Marc Brooker and Michael Deardeuff, "How Amazon Web Services Uses Formal Methods", Communications of the ACM
58(4), April 2015, and Leslie Lamport's abridged version (TLA+ used since 2011 to describe the design of systems,
DynamoDB among them, finding a bug that could lose data); Marc Brooker and Ankush Desai, "Systems Correctness
Practices at Amazon Web Services", Communications of the ACM 68(6), 2025 (the P language, developed at AWS since 2019,
models designs as communicating state machines); Aleks Chakarov and others, "Formally Verified Cloud-Scale
Authorization", ICSE 2025 (an authorization engine called a billion times a second, written in Java, replaced by one
written and verified in Dafny and compiled to Java, deployed in 2024, about four years' work); Robert W. Floyd,
"Assigning Meanings to Programs", Proceedings of Symposia in Applied Mathematics 19, American Mathematical Society,
1967; C. A. R. Hoare, "An Axiomatic Basis for Computer Programming", Communications of the ACM 12(10), October 1969
(its approach essentially due to Floyd, applied to program texts rather than flowcharts); Wolfgang Ahrendt and others
(editors), Deductive Software Verification: The KeY Book, LNCS 10001, Springer, 2016. Run times and results are this
lesson's own runs.

## intro: The last stop: a look ahead
- The tenth stage of the journey, and its last lesson
- Formal verification: proving code correct, for every input
- An interesting area, with tools you can fetch today
- Not ready for most teams yet, and we'll say why
Picture: door
Say: The next stop on the journey is the last one, the tenth stage, and it's a look ahead. [pause 600ms] Our subject
  is formal verification, with a tool called KeY. Formal verification means proving that code is correct, for every
  possible input. [pause 600ms] It's an interesting area, and a Java team can fetch the tools today. But it isn't
  ready for most teams yet. We'll go slowly, and we'll be honest about why.

## intro: What a test shows
- A test runs the code on inputs we chose
- It shows the code works for those inputs
- It says nothing about the inputs we didn't try
Picture: dice
Say: Let's start with what a test can tell us. [pause 600ms] A test runs the code on a few inputs we chose, and
  checks the answers. If it passes, we know the code works for those inputs. [pause 600ms] But only for those. A
  search tested on arrays of ten numbers tells us nothing about an array of a billion.

## intro: What a proof shows
- A proof covers every input, at once
- Every array, every number, every path through the code
- No test can do that
Picture: coverage
Say: A proof is different. [pause 600ms] Instead of running the code, it reasons about it. And that reasoning
  covers every input at once. Every array, every number, and every path through the code. [pause 600ms] So a proof
  could tell us that our search works for an array of any size. No test can do that.

## intro: Our example: an old binary search
- A sorted array of numbers, such as order numbers
- Look in the middle, then keep the half that can hold it
- Repeat until it's found, or nothing is left
- The answer: where the number is, or minus one
Picture: magnifier
Say: Our example is an old binary search, from a shared library. You give it an array of numbers sorted from smallest
  to largest, such as order numbers, and the number you're looking for. [pause 600ms] It looks at the number in the
  middle. If that's too small, the one we want must be in the top half. If it's too large, it must be in the bottom
  half. So it keeps the half that can hold it, and looks in the middle again. [pause 600ms] It stops when it finds
  the number, and says where it is. Or, when nothing is left, it says minus one.

## intro: The midpoint
- Low: the first place still to search
- High: the last place still to search
- The midpoint: halfway between them
- Today's code adds low and high, then halves the sum
Picture: table
Say: Let's look at how it finds the middle. [pause 600ms] The search keeps two positions in the array. Low is the
  first place still to search, and high is the last. The middle, the midpoint, is halfway between them.
  [pause 600ms] Today's code adds low and high together, and divides the sum by two. On paper, that's exactly right.

## intro: When adding goes wrong
- A Java int can't go past about 2.1 billion
- Past that, it wraps round to a negative number
- Low and high over a billion each: the sum wraps
- The midpoint comes out negative
Picture: bug
Say: In Java, it isn't always right. [pause 600ms] A Java int holds whole numbers only up to about 2.1 billion. Add
  past that, and the number wraps round to a large negative number. That's called overflow. [pause 600ms] So when
  low and high are both over a billion, their sum overflows. The midpoint comes out negative, and the search fails.
  It only happens with huge arrays, so no ordinary test ever finds it.

## intro: What the example tests cover
- The search, its midpoint and Java's int, inside the frame
- Seven order numbers, so every sum stays small
- The int never wraps, and every test passes
Diagram: The example tests
Say: Here's what the example tests cover. The search is inside the frame, with its midpoint, and Java's own int
  arithmetic. Everything is real. [pause 600ms] But the tests search an array of seven order numbers. Low and high
  never get anywhere near a billion. So the int never wraps, and every test passes.

## intro: A real bug, for nine years
- The JDK's own binary search had this bug
- Joshua Bloch described it in 2006
- The same code was in a famous book, proved correct
Picture: changelog
Say: This bug is real. [pause 600ms] The JDK's own binary search had it, for about nine years. Joshua Bloch, who
  wrote that code, described the bug in 2006. [pause 600ms] He traced it to a famous book, Programming Pearls, from
  1986, where the same code was proved correct. That proof treated numbers as mathematics does, where they never
  overflow. Hold on to that idea. We'll come back to it.

## intro: A specification: the contract
- What the method needs before it runs
- What it guarantees when it finishes
- Together, they're called a contract
Picture: statement
Say: To prove code correct, we first have to say what correct means. That's called a specification. [pause 600ms]
  For one method, it's a contract, in two parts. What the method needs before it runs. And what it guarantees when it
  finishes. [pause 600ms] For our search, it needs a sorted array. It guarantees that its answer is a place holding
  the number, or minus one when no place holds it.

## intro: JML: the contract as comments
- The Java Modeling Language, JML for short
- Written in comments, so Java ignores it
- Requires: what the method needs
- Ensures: what it guarantees
Picture: braces
Say: In Java, contracts are written in the Java Modeling Language, JML for short. [pause 600ms] JML lives in
  comments above each method, so the Java compiler ignores it, and the code runs exactly as before. [pause 600ms] A
  line starting with the word requires says what the method needs. A line starting with ensures says what it
  guarantees. We'll see the real ones in the code.

## intro: A loop invariant
- A loop runs as many times as it needs
- A proof can't follow every turn one by one
- An invariant: true before the loop, and after every turn
- So it's still true when the loop ends
Picture: queue
Say: Loops make proofs hard. [pause 600ms] A loop runs as many times as it needs, a few times or a billion, so a
  proof can't follow each turn one by one. Instead, we state a loop invariant. That's a fact that's true before the
  loop starts, and stays true after every turn. [pause 600ms] If a turn can't break it, then it's still true when the
  loop ends, however many turns there were.

## intro: The binary search's invariants
- Low and high stay inside the array
- Every number before low is smaller than the one we want
- Every number after high is larger
- So if it's anywhere, it's between low and high
Picture: layers
Say: Here are the binary search's own invariants, slowly. [pause 600ms] First, low and high always stay inside the
  array. Second, every number before low is smaller than the one we want. Third, every number after high is larger.
  [pause 600ms] Put together, they mean this. If the number is in the array at all, it's between low and high. So
  when low passes high, and nothing is left between them, the number isn't there, and minus one is the right answer.

## intro: How a verifier works
- It reads the code, the contract and the invariants
- It turns them into statements of logic
- It proves them, step by step, or gets stuck
Picture: robot
Say: A program that checks a proof like this is called a verifier. [pause 600ms] It reads the code, the contract and
  the loop invariants. It turns them into statements of logic, such as: if the array is sorted, then the answer holds
  the number. Then it proves those statements, one small step at a time. [pause 600ms] Either every step closes, and
  the method is proved. Or the verifier gets stuck.

## intro: Stuck isn't the same as wrong
- A closed proof: correct for every input
- An open proof: the verifier couldn't finish
- It may be a bug, or a missing fact
- It doesn't give you a failing input
Picture: terminal
Say: Getting stuck needs care. [pause 600ms] When a proof closes, the code meets its contract for every input. When
  it stays open, the verifier couldn't finish. That may be a bug. Or the code may be fine, and the verifier needs a
  fact it wasn't given. [pause 600ms] And an open proof doesn't hand you a failing input. Finding out why takes
  more work.

## intro: Every proof has assumptions
- A verifier reasons about a model of Java
- The model decides what an int can hold
- Does adding two ints ever overflow?
Picture: scales
Say: Now, back to that idea from the book. [pause 600ms] A verifier doesn't run Java. It reasons about a model of
  Java, a description of what each piece of code does. And the model makes choices. One of them is what an int can
  hold. [pause 600ms] So here's the question. In the verifier's model, does adding two ints ever overflow?

## intro: When the model isn't Java
- KeY's default: an int never overflows
- Under that model, today's search is correct
- In real Java, it isn't
- A proof is only as good as its assumptions
Picture: twins
Say: In KeY, by default, the answer is no. [pause 600ms] Its default model treats an int as a mathematical whole
  number, which never overflows. Under that model, today's search really is correct, just as it was in the book. In
  real Java, it isn't. [pause 600ms] That's the most important thing in this lesson. A proof is only as good as its
  assumptions. We'll see KeY prove the buggy code, and then switch on Java's own rules.

## intro: What the default-rules proof covers
- The same search and midpoint as the example tests
- KeY covers every sorted array and every number
- KeY's own model of an int stands in for Java's
Picture: magnifier
Say: Here's the first proof, with KeY's default rules. It covers the same search and midpoint as the example tests.
  But KeY takes the place of every caller at once. Every sorted array, and every number. [pause 600ms] Java's own int
  arithmetic is left out. KeY's model of an int stands in for it, a whole number with no limit. So the midpoint is
  proved, and the proof is wrong about Java.

## intro: What the Java-rules proof covers
- The same search and midpoint, over every input
- Java's own rules for an int, in place of KeY's model
- The midpoint can no longer be proved
Picture: boundary
Say: Now the second proof. It covers the same search and midpoint, and KeY still covers every input. This time, Java's
  own rules for an int take the place of KeY's model. A sum past the largest int wraps round. So KeY can't prove the
  midpoint keeps its contract, and that proof stays open.

## intro: The tools on Maven Central
- KeY: proves real Java against JML contracts
- JavaSMT, with solvers such as Princess and Z3
- The Checker Framework: a lighter kind of proof
Picture: map
Say: Before the code, an honest look at the landscape. A tool a company can use has to come from the binary
  repository it uses, Maven Central or its own copy, such as Artifactory or Nexus. [pause 600ms] Three kinds of tool
  pass that test today. KeY proves real Java against JML contracts. JavaSMT drives solvers, such as Princess and Z3.
  And the Checker Framework gives a lighter kind of proof.

## intro: KeY: pros and cons
- Reads the real Java, and proves every input
- On Maven Central since version 3.0, under GPL-2.0
- Needs Java 21, and reads only part of Java
- An open proof needs an expert, and KeY's windows
Picture: plug
Say: First, KeY. It reads the Java you ship, and proves it for every input. It's been developed for over twenty
  years, at universities in Germany and Sweden. [pause 600ms] Since version 3.0, it's on Maven Central, under the GPL
  licence, so we keep it to the tests. [pause 600ms] But it needs Java 21, and it reads only part of Java: plain,
  single-threaded code. And when a proof stays open, finding out why takes an expert, in KeY's own windows.

## intro: Solvers: pros and cons
- A solver answers questions about formulas
- Princess runs on any JVM, Z3 needs native code
- It gives a counterexample when one exists
- But you write the formula, not the Java
Picture: switch
Say: Next, solvers. A solver answers questions about formulas, such as: can these two numbers ever add up past
  the largest int? [pause 600ms] JavaSMT drives several solvers from Java. Princess runs on any JVM. Z3 is faster, but
  needs native libraries. [pause 600ms] A solver's great strength is that it gives a counterexample, an input that
  breaks the formula. Its weakness is that you write the formula yourself, by hand, from the Java. If you translate
  the Java wrongly, it proves the wrong thing.

## intro: Checkers: pros and cons
- The Checker Framework runs as part of the compiler
- Proves one kind of error absent from all the code
- Nulls, bad indexes, leaked resources
- Cheap enough for every build, but not overflow
Picture: tag
Say: Then, the Checker Framework. It runs as part of the Java compiler, and proves that one kind of error never
  happens, anywhere in a codebase. [pause 600ms] For example, no null is ever dereferenced, or no resource is ever
  leaked. That's cheap enough for every build, and it's used at scale. [pause 600ms] But it proves one kind of error
  absent, not that a function is correct. And its manual says that it doesn't check for overflow.

## intro: Tools not on Maven Central
- OpenJML: JML checked automatically, its own downloads
- TLA+: designs, not code, snapshots only
- Dafny: its own language, needs .NET
- JBMC: a native program
Picture: folders
Say: Several well-known tools aren't on Maven Central. [pause 600ms] OpenJML checks JML automatically, but comes as
  downloads from GitHub. TLA+ checks designs, not code, and publishes only snapshots. Dafny is a language of its own,
  and its verifier needs dot net. JBMC is a native program. [pause 600ms] Inside most companies, a tool that doesn't
  come through the repository manager, or needs an install, never reaches a developer's machine.

## intro: What it can't do yet
- It reads only part of Java
- Library calls need contracts of their own
- Invariants take expert effort
- Many successes prove a model, not the code
Picture: boundary
Say: So, what can't formal verification do for a Java team today? [pause 1600ms] It reads only part of Java. Threads,
  reflection and most of the JDK's library are out of reach. Every library call needs a contract of its own. Writing
  invariants takes expert effort. [pause 600ms] And many of its industrial successes prove a model of the design, not
  the code. A model can be right while the code is wrong.

## intro: Where it has been used
- KeY found a bug in the JDK's sort, and proved a fix
- AWS checks designs with TLA+ and P
- AWS rewrote a Java engine in Dafny, and proved it
Picture: server
Say: It has real successes. [pause 600ms] In 2015, researchers used KeY on the JDK's own sort, TimSort. They found
  inputs that crash it, and proved a fixed version correct. [pause 600ms] Amazon Web Services has checked the designs
  of systems such as DynamoDB with TLA+ since 2011, and with a language called P since 2019. [pause 600ms] And in
  2025, AWS described replacing a Java authorization engine, called a billion times a second, with one written and
  proved in Dafny. They chose to rewrite the Java, rather than prove it.

## intro: When it's worth it today
- Small functions, with no outside calls
- Where a mistake costs a lot: money, security
- Core algorithms: searching, sorting, bounds
Picture: files
Say: When is it worth it today? [pause 1600ms] For small functions that call nothing outside themselves, where a
  mistake is expensive and hard to test for. Money arithmetic. A security check. A core algorithm, such as a search
  or a sort. [pause 600ms] For a few functions like that, a proof in the build can be worth the effort.

## intro: What to reach for first
- Property-based tests: thousands of generated inputs
- Metamorphic tests: answers checked against each other
- Type checkers: one kind of error, everywhere
- lesson: Property-based testing (property-based-testing)
- lesson: Metamorphic tests (metamorphic-tests)
Picture: basket
Say: For everything else, reach for the cheaper techniques first. [pause 600ms] Property-based tests try thousands
  of generated inputs, and would very likely find this overflow. Metamorphic tests check answers against each other.
  And type checkers rule out one kind of error everywhere. [pause 600ms] They prove less, and cost far less.

## intro: What we'll do in the code
- Add KeY to the build, as a test dependency
- Read the contract and the loop invariants
- Prove today's code with KeY's defaults, then Java's rules
- Make the open proof concrete, then prove the fix
Picture: checklist
Say: Here's what we'll do in the code. [pause 600ms] First, we add KeY to the build. Then we read today's binary
  search, with its contract and loop invariants. We prove it with KeY's default rules, and then with Java's own
  rules for an int. A plain test makes the open proof concrete. And finally, we prove the fix.

Include: how-we-build

## closing: Where the idea came from
- Robert Floyd: meanings for programs, 1967
- Tony Hoare: an axiomatic basis for programming, 1969
- JML, from the late 1990s, and KeY, from 1998
Picture: book
Say: The idea is older than most programming languages in use today. [pause 600ms] In 1967, Robert Floyd showed how
  to attach statements to the steps of a program, and prove them. In 1969, Tony Hoare turned that into rules for
  reasoning about program text, with the loop invariant at its heart. [pause 600ms] JML brought contracts to Java in
  the late 1990s, and KeY began in 1998, at the University of Karlsruhe.

## closing: Find out more
- https://www.key-project.org/ — KeY's website, and the KeY book
- https://www.cs.ucf.edu/~leavens/JML/index.shtml — the Java Modeling Language
- https://research.google/blog/extra-extra-read-all-about-it-nearly-all-binary-searches-and-mergesorts-are-broken/ — Joshua Bloch on the binary search bug
- https://github.com/sosy-lab/java-smt — JavaSMT, for the exercise
- {lessons-repo}/tree/main/lessons/formal-verification — run this lesson yourself: its tests, and the landscape in full
- Exercise: ask the solver Princess, through JavaSMT, for a counterexample to today's midpoint; the README has the steps
Picture: globe
Say: To find out more, follow the links on screen: KeY's website, the Java Modeling Language, and Joshua Bloch's
  account of the bug. The lesson's README has the whole landscape, tool by tool. And try the exercise. Ask a solver
  for the two indexes that break today's midpoint, and give them to the code.
