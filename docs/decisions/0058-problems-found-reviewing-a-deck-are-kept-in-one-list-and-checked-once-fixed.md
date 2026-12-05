---
status: accepted
decision-makers: Lessons maintainers
group: Videos and slides
---

# Problems found reviewing a deck are kept in one list, and checked once fixed

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

A person reviews a lesson by watching its deck as a viewer would: slides, live runs and voice. They see problems as
they go (a word said wrong, a slide too fast, a point that doesn't land), but noting each one by hand breaks the
watching, and a fix later means finding the slide and the sentence again. How does a person mark a problem while
watching, so the problems can be worked through later without watching the whole deck again?

## Decision Drivers

* Marking a problem takes one key and a few words, and the deck waits while they are typed
* Each problem says where it is: the lesson, the slide and the sentence the voice was saying
* Fixing works from the list alone, and checking a fix plays only the slides that changed
* Published decks, and decks used inside a company, are unchanged

## Considered Options

* A Problem button in the deck, in review mode, saving to one list in the repository
* A Problem button on the voice review's page
* Problems kept in the browser of a published deck and exported
* Each problem an item in the backlog

## Decision Outcome

Chosen: **a Problem button in the deck, in review mode, saving to one list in the repository**. A deck is in review
mode where the voice review runs on the same machine (`./gradlew :production:voice-review:reviewVoice`); it already
answers there for the Edit voice button, and anywhere else no review button appears. Problem, or X, pauses the deck
and opens a box for a note, which may be left empty; Enter keeps it, Escape doesn't, and the deck plays on. The
review writes it to `review/problems.md`, under "Open", with its lesson, slide number and title, and the sentence the
voice was saying, worked out from how far through the slide's clip it was. A fix moves its problem to "Fixed, to
check" with a Fix line saying what changed. The deck's Check fixes button then plays each fixed problem's slide,
found by its title, then its number, with Accept, which deletes it, or Still wrong, which opens it again with the new
note, the old one and the fix tried.

### Consequences

* Good, because a review is watching, with one key to press, and fixing is working down a list.
* Good, because the list lives in the repository: anyone fixing, a person or an assistant, reads the same file, and git
  keeps what has gone.
* Good, because checking a fix plays its slide again, and nothing else.
* Bad, because review mode needs the production machine, where the voice review runs; reviewing elsewhere means
  noting problems another way.
* Bad, because the sentence is found from the time through the clip, so on a slide with very uneven sentences it can
  name the one next to it. The slide is always right.

## More Information

The voice review's [README](../../production/voice-review/README.md) says how to use it. The list's form, and the
reading and writing of it, are in the voice review's `problems` package; the deck's side is in
`lessons/_shared/slides/deck.js`.
