---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# Each exercise finds a bug of its own

**Decided by:** Lessons maintainers · **Status:** accepted · **Updates:**
[Every lesson has an exercise whose answer the build checks](0029-every-lesson-has-a-checked-exercise.md)

## Context and Problem Statement

Every lesson ends with an exercise that starts from today's code, with its answer checked by the build. The first
exercises asked the reader to take a step the deck had nearly taken: find the lesson's bug again, or add the test the
deck described. A reader could pass by copying the slides, without ever using the technique on something new, and
nothing showed whether they could. What must an exercise ask for?

## Decision Drivers

* Passing the exercise shows the reader can use the technique, not that they watched the deck
* The exercise stays small, in the same code, with the same tools
* The build still checks the answer

## Considered Options

* Each exercise finds a second, narrower bug of its own in today's code
* The exercise finds the lesson's bug again, with the technique
* The exercise extends the lesson's tests, with no bug to find

## Decision Outcome

Chosen: **each exercise finds a bug of its own**: a second, narrower fault in today's code that the deck never
mentions, found with the lesson's technique. For example, the summary ignores its clock, an order of exactly £100 gets
no fraud check, the batch writer rewrites its file for every chunk, and the refund client drops refunds of 1p. The
answer, in the `answer/` package, has the test that finds it and the fix, and `./gradlew check` runs it.

### Consequences

* Good, because only a reader who uses the technique finds the bug, so passing means it's learnt.
* Good, because the answer adds a test and a fix the deck doesn't show, so it's worth reading after trying.
* Bad, because today's code must hold a second, believable bug, planted so the deck's own tests don't find it.

### Confirmation

Review checks that each lesson's answer tests a fault the deck and its fixed code don't cover; the lesson checks
require every lesson's `answer` package and Exercise section.

## Pros and Cons of the Options

### Find the lesson's bug again

* Bad, because the reader can copy the deck, and the answer is the fixed code again.

### Extend the tests, with no bug

* Bad, because there is nothing to find, so nothing shows the new test matters.
