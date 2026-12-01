# Narration: nested tests

One item per scene of [nested-tests.scenes](nested-tests.scenes). The intro and closing slides have their own narration,
in [nested-tests.slides.md](nested-tests.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Nested tests and display names are part of
   it, so there is nothing more to add.
3. Here is the code under test, today's loan. A loan starts as requested. Approving it checks the loan is still
   requested, and refuses otherwise.
4. Repaying should check the same way, that the loan is approved. But it checks only one thing: whether the loan is
   already repaid. So a loan that was never approved gets through.
5. These are flat tests: one long list of 4, where each name packs in a situation and a result. The first two say a
   new loan is requested, and that approving it approves it.
6. The other two are about repaying: an approved loan can be repaid, and a repaid one can't be repaid again. They all
   pass, because none of them asks about repaying a requested loan. Can you spot what's missing? In a list like this,
   it's hard to tell.
7. Now, nested tests. The outer class is about a loan, and every test gets a new one. The first group inside it is
   for a requested loan. Its display name reads as words: when requested.
8. Each group asks the same 2 questions. Can it be approved? Yes. Can it be repaid? No. [pause 600ms] Laid out by
   situation, that second question is the one the flat tests never asked.
9. The same two questions come next, for an approved loan. The group's set-up step runs before each of its tests, and
   approves the loan.
10. Lower down, the group for a repaid loan does the same. Its set-up step approves the loan, and then repays it.
11. We run the tests against today's loan. The report reads like a specification. And one line fails: a requested loan
    can be repaid. That's money paid back that was never lent. The flat tests never asked.
12. Next, the fix. Approving names the state it starts from, requested. Repaying names its own, approved.
13. Both go through one check. If the loan isn't in the state the step starts from, the step is refused. Otherwise
    the loan moves on. We run the same tests. [pause 1s] Every situation behaves as it should.
