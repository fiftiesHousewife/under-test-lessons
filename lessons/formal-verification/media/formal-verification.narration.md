# Narration: formal verification

One item per scene of [formal-verification.scenes](formal-verification.scenes). The intro and closing slides have
their own narration, in [formal-verification.slides.md](formal-verification.slides.md). Written to be spoken.

1. Step one. Add KeY to the version catalogue. Version 3.0 is the first on Maven Central, so it comes through a
   company's repository manager like any other library. It's under the GPL licence, which is why we keep it to the
   tests. Below it are JavaSMT and two solvers, Princess and Ostrich. They're only for the exercise.
2. Step two. Add KeY as a test dependency. It runs only in the tests, and nothing we ship contains it. [pause 600ms]
   The comment above it explains one more thing. Gradle reads KeY's own description of its dependencies, so KeY's test
   libraries stay out. A Maven build would need to exclude them. The exercise's libraries are test dependencies too.
3. Step three. Two settings for the test run. KeY reads Java source, not compiled classes, so we tell it where the
   source is. [pause 600ms] And KeY keeps a settings folder of its own, by default in your home folder. Its key home
   setting moves that folder into the build folder, so a run changes nothing outside the lesson.
4. Here is the code under test, today's binary search, and its contract. Take it slowly. [pause 600ms] The comment
   above the method is JML. The first two lines say what the method requires. The array isn't null, and every number
   is no larger than the next, so it's sorted. [pause 600ms] The next two say what it ensures. Either the answer is a
   place in the array that holds the number, or it's minus one. And when it's minus one, no place in the array holds
   the number. [pause 600ms] The last line says the method changes nothing.
5. Now the loop, and its invariants, in the comment just above it. [pause 600ms] Low stays at zero or more, and no
   more than one past high, and high stays inside the array. Every number before low is smaller than the one we
   want. Every number after high is larger. [pause 600ms] The line that starts with decreases says how far apart low
   and high are, and it gets smaller every turn. That's how the verifier knows the loop ends. [pause 600ms] Inside
   the loop, each turn asks for the midpoint.
6. The midpoint has its own small contract. It requires low to be zero or more, and no more than high. It ensures the
   answer lies between low and high. [pause 600ms] And here's today's code for it. Add low and high, then divide by
   two. This is the line that overflows.
7. These are the example tests the search has today. They search an array of seven order numbers. They find the
   first, the middle and the last, and get minus one for a number that isn't there. [pause 600ms] They pass on today's
   code, and on the fix. No sum here comes anywhere near the largest int.
8. This helper runs KeY from a test, without KeY's windows, in the way KeY's own example program does. [pause 600ms]
   It sets the rules for an int, loads the lesson's source, and asks KeY to prove each contract of the class with its
   automatic prover. [pause 600ms] It returns the methods whose proofs stayed open. An empty list means every
   contract is proved.
9. These are the two sets of rules. The first changes nothing, so KeY uses its default, where an int never overflows.
   The second switches on Java's own rules for an int.
10. Here is the first proof test. It asks for the proofs still open with KeY's default rules, and expects none. The
    second proof test is the same, with Java's rules.
11. We prove today's code with KeY's default rules. [pause 1s] It passes. KeY proved every contract, the midpoint
    included. [pause 600ms] And that proof is wrong about Java. Under KeY's default model, adding two ints never
    overflows, so the buggy midpoint is correct there. This is the trap, and it's an easy one to fall into.
12. Now the same proof of today's code, with Java's rules for an int. [pause 1s] This time it fails. One proof stays
    open, the proof of today's midpoint. [pause 600ms] Notice that the search itself is still proved. KeY proves each
    method on its own, and trusts the contracts of the methods it calls. So the search is correct, as long as the
    midpoint keeps its contract. And the midpoint can't be proved to keep it.
13. An open proof says KeY couldn't finish. It doesn't say why, or give us a failing input. So we write a plain
    test, with two indexes we chose. 1.2 billion and 1.5 billion. They're places in an array of a billion and a half
    numbers, but the test needs no array. It asks only for their midpoint, and expects it between them.
14. We run the midpoint test on today's code. [pause 1s] Today's code answers minus 797 million. Their sum went past
    the largest int, and wrapped round.
15. And here is the fix. Instead of adding low and high, it takes half the distance from low to high, and adds that
    on to low. That can never go past high, so it never overflows. [pause 600ms] We run every test on the fix.
    [pause 1s] All eight pass. Both proofs close, with KeY's defaults and with Java's rules. [pause 600ms] The fixed search is
    proved for every sorted array and every number, under the rules Java really uses.
