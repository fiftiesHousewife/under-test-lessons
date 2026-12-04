---
status: accepted
decision-makers: Lessons maintainers
group: Videos and slides
---

# Each lesson shows its own people, from a cast of fifty

**Decided by:** Lessons maintainers · **Status:** accepted · **Updates:**
[Pictures are hand-drawn figures from Open Peeps](0015-pictures-are-hand-drawn-figures-from-open-peeps.md) ·
**Updated by:** [People are handed out along the series](0046-people-are-handed-out-along-the-series.md): each lesson's
people follow on from the lesson before it, in place of a hash of its id

## Context and Problem Statement

The slides' pictures had one person for each kind of slide, so every deck showed the same ten people, and they were
much alike: mostly young, standing, with short dark hair. Watching the series, people noticed how little variety there
was. Who should a lesson's slides show, and how is the choice made?

## Decision Drivers

* People of every sort in the series: women and men, younger and older, many kinds of hair, headwear, glasses and
  beards, a wheelchair user, people with a prosthetic leg
* A deck is built the same each time, so rebuilding it changes nothing
* Neighbouring lessons look different; one deck does not show the same person twice
* Branding and the colour look keep working; nothing downloads at run time

## Considered Options

* A cast of about five people for each kind of slide, one chosen for each lesson from a hash of its id (a number
  worked out from its letters)
* People chosen at random each time a deck is built
* A person named on each slide, by hand

## Decision Outcome

Chosen: **a cast of five people for each kind of slide, fifty in all, drawn from the same Open Peeps parts in the same
black ink.** The first ten figures stay as the first of each five. The figures are `figures/<kind>-<number>.svg`.

* `composePictures` writes each picture of the ink set with the first person, as before, and a folder of the picture's
  name with it drawn with every person of its kind (`pictures/ink/magnifier.svg`, and `pictures/ink/magnifier/why-1.svg`
  to `why-5.svg`).
* The deck builder chooses one drawing of each picture for the lesson, starting from a hash of the lesson's id (a
  number worked out from its letters, CRC-32), and passes over anyone the deck already shows; when a deck has more
  pictures of a kind than people, it shows each person in turn.
* A picture with no folder of drawings is shown as it is, so the colour set and a company's own pictures are unchanged.

### Consequences

* Good, because the series shows many different people, and each lesson always the same ones.
* Good, because a company can add drawings of its own pictures the same way, in a folder of the picture's name.
* Bad, because the ink set is about eight times larger, about 8 MB of SVG in the repository.
* Bad, because a hash can give two neighbouring lessons the same person for a kind, one time in five.
* Bad, because a standing person drawn whole is smaller in the frame than a person drawn to the waist.

### Confirmation

Unit tests check that the choice is stable for a lesson, varies across lessons, and repeats nobody in a deck while
anyone else is left. The figures are looked at in a built deck.

## Pros and Cons of the Options

### People chosen at random each build

* Bad, because every rebuild would change every deck.

### A person named on each slide

* Good, because the writer chooses.
* Bad, because it is one more thing to write on every slide of every lesson.
