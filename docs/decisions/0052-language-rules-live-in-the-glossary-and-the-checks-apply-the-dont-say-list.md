---
status: accepted
decision-makers: Lessons maintainers
group: Videos and slides
---

# Language rules live in the glossary, and the checks apply the don't-say list

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

Reviewing every deck with its voice taught many rules about words: describe the example once, keep bullets plain,
never read code aloud, end a sentence on what matters, say what a status code means. They were written down wherever
they came up: in the slides skill, in the lesson skill, in review notes and in the checks. The copies disagreed, and a
writer following one missed rules kept in another. Some mistakes, such as "this repository" or an invented "someone",
crept back into every new deck. Where do the rules live, and which does a machine enforce?

## Decision Drivers

* A writer, or an assistant, finds every rule in one place
* A rule agreed once stays agreed, in every new deck
* What a machine can spot, a machine checks

## Considered Options

* One home for the rules, `GLOSSARY.md`, with the phrases a machine can spot in a list the deck checks apply
* Rules in each skill, where they are used
* Rules in the glossary only, checked by review alone

## Decision Outcome

Chosen: **every language rule lives in [GLOSSARY.md](../../GLOSSARY.md)**: its words, its "Writing for the voice"
rules and its "Don't say" table. The skills keep only how to mark a file up, and point to the glossary for the rest.
The phrases a machine can spot are also in
[`lessons/_shared/dont-say.txt`](../../lessons/_shared/dont-say.txt), each a pattern with its reason, and the deck
checks fail any slide or narration that uses one. A phrase agreed in review goes in both.

### Consequences

* Good, because a writer reads one file, and the skills can't disagree with it.
* Good, because a phrase on the list can't come back unnoticed.
* Bad, because the list catches only patterns: most rules, such as describing the example once, still need review.
* Bad, because a pattern too broad fails good sentences, and is narrowed by hand.

### Confirmation

`./gradlew :lessons:video-tools:checkLessonDecks`, part of `check`, applies `dont-say.txt` to every slide and
narration; the skills' checklists point to the glossary.

## Pros and Cons of the Options

### Rules in each skill

* Good, because a rule sits where it is used.
* Bad, because the copies drift, which is the problem this record solves.

### Glossary only, by review

* Bad, because a phrase fixed in one deck returns in the next.
