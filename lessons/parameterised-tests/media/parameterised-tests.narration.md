# Narration: parameterised tests

One item per scene of [parameterised-tests.scenes](parameterised-tests.scenes). The intro and closing slides have their
own narration, in [parameterised-tests.slides.md](parameterised-tests.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Parameterised tests come with it, so there is
   nothing more to add.
3. The lesson's build file adds one switch, to choose the calculator in use today or the fixed one, and always
   reruns the tests.
4. Here is the code under test. It divides the price by five, in whole pence, so it drops any part of a penny.
5. These are copy-pasted tests, one method per test case. The first checks that nothing net gives no VAT. Each new
   test case costs a whole copied method, with its own name, so there are only a few.
6. Look at the amounts in the other two: 1 pound and 10 pounds. Each divides by five, so rounding never comes into it.
   The awkward amounts never made it in. So the bug in the calculator, the part of a penny it drops, goes unnoticed.
7. Now, the parameterised test: one test that runs once for each row of a table. JUnit's parameterised test annotation
   gives each run a name, made from its row, so every run reads as a sentence.
8. Below it, the rows are comma-separated values: a price, and the VAT it should give. They include every way a fifth
   of a penny can round. The highlighted row is the case the copy-pasted tests never had: 3 pence, which should give 1
   penny. A new test case costs one more row, so 3 pence gets its turn.
9. The check itself is written once. It asks the calculator for the VAT on each row's price, and compares it with the
   row's answer. A row that fails is reported on its own.
10. We run the tests against the calculator in use today. The copy-pasted tests pass. Three rows of the table fail,
    and JUnit reports each one by its name, so the failure says which test case broke. Three pence net should give
    one penny of VAT, and gives none. The new row caught the bug. The table only made that row cheap to add.
11. Next, the calculator that rounds to the nearest penny. We run the same tests. [pause 1s] Every row passes.
