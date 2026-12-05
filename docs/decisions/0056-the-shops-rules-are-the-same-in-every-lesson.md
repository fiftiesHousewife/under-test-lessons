---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# The shop's rules are the same in every lesson

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

Many lessons' examples are parts of a shop: prices, VAT, refunds, delivery. Each lesson's code was written on its
own, and their rules drifted. The parameterised tests lesson teaches that VAT worked out as net times rate over 100
rounds down, and calls that the bug; the JUnit extensions and embedded Jakarta EE lessons did exactly that in their
fixed code. A reader who meets the same rule twice, right in one lesson and wrong in the next, can't tell which is
meant. How do the lessons' business rules relate to each other?

## Decision Drivers

* No lesson's fixed code has the bug another lesson teaches
* A reader who has learnt a rule in one lesson finds it the same in the next
* Each lesson's example stays small and its own

## Considered Options

* A rule the examples share is the same in every lesson, kept in step by review
* One shared library of the shop's rules, used by every lesson
* Each lesson's rules its own, whatever the others do

## Decision Outcome

Chosen: **a business rule that several lessons' examples share is the same in every lesson**: VAT is rounded to the
nearest penny, halves up, and a credit prints with its sign, as -£0.05. Each lesson keeps its own code, so it stays
small and readable on its own; when a rule changes in one lesson, every lesson with that rule changes with it.
Today's code may break a rule only where that is the bug its lesson teaches.

### Consequences

* Good, because the fixed code never contradicts a lesson, and a reader sees one shop.
* Good, because each lesson's code still reads alone, with no shared library to open.
* Bad, because nothing but review keeps the copies in step, and a new lesson must follow the rules already set.

### Confirmation

Review checks a new lesson's shared rules against the others; each lesson's tests check its own copy, as `PricesTest`
checks rounding and credits.

## Pros and Cons of the Options

### One shared library

* Good, because one copy can't drift.
* Bad, because each lesson must show its code on its slides, and a shared library hides it, and couples every lesson
  to the others.

### Each lesson its own rules

* Bad, because a lesson's fixed code can hold another lesson's bug, as VAT did.
