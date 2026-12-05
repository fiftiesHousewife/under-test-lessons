---
status: accepted
decision-makers: Lessons maintainers
group: Videos and slides
---

# The voice is made the same way every time, and each clip says who made it

**Decided by:** Lessons maintainers · **Status:** accepted · **Keeps from:**
[Companies receive finished videos and never run the voice](0025-companies-receive-finished-videos-and-never-run-the-voice.md),
which [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) replaced

## Context and Problem Statement

Each deck's voice is a set of clips, one for each slide, made by the Kokoro voice on the machine that voices the decks,
or recorded by a person inside a company
([Inside a company, a person records the voice](0027-inside-a-company-a-person-records-the-voice.md)). A speech
engine's output depends on its Python packages and model files: a newer package or a different model sounds different,
so a deck voiced a month later can change voice halfway through. And once a person has recorded some clips and the
engine made the rest, nobody can tell which clip came from where. How is the voice kept the same, and how is each
clip's origin known?

## Decision Drivers

* A clip made today sounds like one made last month, from the same words
* Revoicing one slide doesn't change how the rest sound
* Every clip says whether a person or the engine made it, and from what

## Considered Options

* Pin the voice's packages with hashes, check its models, and keep a ledger of who or what made each clip
* Install the voice's latest packages and models each time
* Pin the packages, with no record of each clip's origin

## Decision Outcome

Chosen: **the voice is made the same way every time, and a voice ledger beside each deck's clips says who or what made
each one.**

* `production/deck-voice/voice-requirements.txt` pins all 16 of the voice's Python packages to a version and to the
  SHA-256 of every file published for each, and the voice installs with `--require-hashes`. Only `kokoro-onnx` is
  used.
* `setUpLessonVoice` checks both model files against the SHA-256 of the copies every lesson was voiced with, and
  refuses a file that differs.
* Each deck's `voices.txt` has a line for each clip: `voice <key> <engine>`, naming the engine, its voice, and the
  versions of its models, packages and script, or `person <name>` for a recording. The deck checks report each deck's
  mix of voices.

### Consequences

* Good, because a revoiced slide sounds like its neighbours, and a deck stays one voice.
* Good, because a company that records some clips can see which slides are still the engine's.
* Bad, because a newer, better voice model is adopted only by deciding to, and then every deck is revoiced.
* Bad, because pinning to file hashes needs the hashes updated by hand when a package is raised.

### Confirmation

`setUpLessonVoice` refuses a model that differs; `--require-hashes` refuses a package that differs; the deck checks
report each deck's voices from its `voices.txt`.

## Pros and Cons of the Options

### The latest packages and models each time

* Bad, because a deck voiced in two sittings can change voice between slides.

### Pinned, with no ledger

* Bad, because a deck mixing a person's clips with the engine's can't say which is which.
