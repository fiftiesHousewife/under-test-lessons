# Narration: nested tests

One item per scene of [nested-tests.scenes](nested-tests.scenes). The intro and closing slides have their own narration,
in [nested-tests.slides.md](nested-tests.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Nested tests and display names are part of
   it, so there is nothing more to add.
3. Here is the code under test, today's loan. Its repay step checks only one thing: whether the loan is already
   repaid. A loan that was never approved gets through.
4. These are flat tests: one long list of 4, where each name packs in a situation and a result. They all pass, because
   none of them asks about a requested loan. Can you spot what's missing? In a list like this, it's hard to tell.
5. Now, nested tests. The first group is for a requested loan. Its display name reads as words: when requested.
   Each group asks the same 2 questions. Can it be approved? Yes. Can it be repaid? No.
6. The same two questions for an approved loan, and again for a repaid one, lower down. Each group's set-up step runs
   before each of its tests, and puts the loan in that state: approved, or approved and then repaid.
7. We run the tests against today's loan. The report reads like a specification. And one line fails: a requested loan
   can be repaid. That's money paid back that was never lent. The flat tests never asked.
8. Now the loan that allows each step only from the state before it. We run the same tests. [pause 1s] Every situation
   behaves as it should.
