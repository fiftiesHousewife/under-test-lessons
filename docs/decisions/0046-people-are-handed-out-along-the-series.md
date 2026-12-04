---
status: accepted
decision-makers: Lessons maintainers
group: Videos and slides
---

# People are handed out along the series, so neighbours differ and no two lessons show the same set

**Decided by:** Lessons maintainers · **Status:** accepted · **Updates:**
[Each lesson shows its own people, from a cast of fifty](0043-each-lesson-shows-its-own-people-from-a-cast-of-fifty.md)

## Context and Problem Statement

Each lesson chose its people from a hash of its id (a number worked out from its letters), as the
[cast of fifty](0043-each-lesson-shows-its-own-people-from-a-cast-of-fifty.md) decided. A hash knows nothing of a
lesson's neighbours: in the series as published, every pair of neighbouring lessons shared someone, 133 people in
all, and nothing stopped two lessons showing exactly the same people. How should the people be chosen so that
neighbours look different and every lesson has a set of its own?

## Decision Drivers

* Neighbouring lessons share nobody, wherever there are people enough
* No two lessons show the same set of people
* A deck is built the same each time, from the repository's files alone
* Nothing to write on the slides, and a company's own drawings keep working

## Considered Options

* People handed out in turn along the series, in the published index's order
* The hash kept, with a check that fails the build when neighbours share someone
* A person named on each slide, by hand

## Decision Outcome

Chosen: **people handed out in turn along the series.** The series is the catalogue's order, as the published index
lists it, then any lesson with slides the catalogue doesn't list yet, by id. Each lesson starts each kind of person
with the one after the last that the lesson before it showed, and shows them in turn, as before. Where an earlier
lesson already shows the same set of people, one kind starts further on; a series where no kind can move far enough
is refused, naming the lesson, so the build fails rather than repeat a set.

* Pictures whose folders hold the same drawings share their people, so a magnifier and a checklist take turns from
  the same five.
* In the series today, neighbours share 51 people, not 133, and all of them are explaining people where the two decks
  together show more than the five there are; 22 pairs of neighbours share someone, not 43. All 44 sets differ.

### Consequences

* Good, because neighbouring lessons look different wherever they can, and each lesson has its own set.
* Good, because it needs nothing written on the slides, and still builds the same deck each time.
* Bad, because adding a lesson, or moving one in the catalogue, changes the people of every lesson after it, so their
  decks are rebuilt.
* Bad, because building one deck reads every lesson's slides, to know where the series has got to.

### Confirmation

Unit tests check that each lesson starts after the one before, that neighbours share nobody when there are people
enough, that a lesson whose set is taken moves one kind on, and that a series with more lessons than sets is
refused. Building the decks checks the real series.

## Pros and Cons of the Options

### The hash kept, with a check

* Good, because a lesson's people never change when others are added.
* Bad, because a failing check leaves the writer nothing to change but the lesson's id.

### A person named on each slide

* Good, because the writer chooses.
* Bad, because it is one more thing to write on every slide of every lesson, and to keep different across lessons.
