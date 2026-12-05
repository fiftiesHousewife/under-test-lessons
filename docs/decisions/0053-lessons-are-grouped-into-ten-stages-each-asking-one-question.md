---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# Lessons are grouped into ten stages, each asking one question

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

The series has some fifty lessons. Grouped by kind of test (unit, integration, contract, end to end), they tell a
reader what each test is, but not what to do first. A team that inherits old code needs an order: stop the damage,
find out what the tests are worth, pin down what the code does, then change it safely. And when each place names a
group differently, the catalogue, the READMEs, the decks and the search disagree, and the reader loses the thread.
How are the lessons grouped, and how is each group named?

## Decision Drivers

* A team with old code can tell which lessons help now, and which later
* Each group is named and asked the same way in every place it appears
* A lesson's group says when it helps; its level says how hard it is
  ([Lessons are levelled by their technique](0037-lessons-are-levelled-by-their-technique.md))

## Considered Options

* Stages of a journey through old code, each asking a team's question
* Groups by kind of test
* One list, ordered by level

## Decision Outcome

Chosen: **the lessons are grouped into ten stages of a journey through old code, each asking one question, worded
the same everywhere**: in [the catalogue](../../lessons/CATALOGUE.md), both READMEs, the overview deck, each lesson's
intro slide and the published index.

| Stage | Question |
|---|---|
| Plug the leaks | What secrets or personal data could leak? |
| Take stock | Can the tests we have now be trusted? |
| Pin it down | What does the code do now, right or wrong? |
| Dig deeper | What is the code really for? |
| Unplug it | How do we test it without the real systems around it? |
| Open it up | How do we test code that won't let us in? |
| Change with a safety net | How do we change it without breaking it? |
| Stop the rot | How do we keep it from getting worse? |
| Hone the tests | How do we write tests that stay useful? |
| Looking ahead | Can we prove the code is right, for every input? |

The overview lesson, *Testing old Java code: a journey*, comes before them all and walks through every stage. Taking
stock, pinning it down and digging deeper happen side by side once all three are introduced. Looking ahead holds
techniques few teams use yet, such as formal verification.

### Consequences

* Good, because a reader starts from the question their team is asking, and finds its lessons together.
* Good, because one wording means the search, the index and the decks all point the same way.
* Bad, because a lesson that helps in two stages is listed in one, and the other points to it.
* Bad, because a new stage, or a changed question, must be changed in every place at once.

### Confirmation

Review keeps each stage's name and question identical in the catalogue, the READMEs and the overview deck; the lesson
checks hold the catalogue and the lessons index to each other.

## Pros and Cons of the Options

### Groups by kind of test

* Good, because the names are the industry's own.
* Bad, because they say what a test is, not when a team with old code needs it.

### One list by level

* Bad, because level says how hard a technique is to learn, not when it helps.
