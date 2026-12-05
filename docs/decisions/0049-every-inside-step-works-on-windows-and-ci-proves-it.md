---
status: accepted
decision-makers: Lessons maintainers
group: Using the lessons in a company
---

# Every inside step works on Windows, and CI proves it

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

Many company laptops run Windows ([Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md)).
The lessons were written and checked on macOS and Linux, where a shell script, a path with forward slashes or a file
with Unix line endings all just work. On Windows, the same lesson can fail: `gradlew` won't run, a test comparing
printed lines fails on carriage returns, a command in a README doesn't exist. Which steps must work on Windows, and how
do we know they do?

## Decision Drivers

* A person on a Windows laptop inside a company can run every lesson and every step meant for them
* A step that breaks on Windows is found by CI, not by a reader
* Production steps, which run on one machine that voices the decks, aren't held to more than they need

## Considered Options

* Every inside step works on Windows, checked by a required Windows CI job
* Everything works on Windows, production steps included
* Only the lessons' examples work on Windows

## Decision Outcome

Chosen: **every inside step works on Windows**
([which group each step is in](0026-what-runs-inside-a-company-is-kept-apart-from-what-makes-videos.md)): the lessons
and their checks, rebuilding, drawing and publishing the decks, keeping live runs' output, and the recording script.
A required `windows-latest` CI job runs `check` with `gradlew.bat`, as a person there runs it.

* `.gitattributes` keeps approved files and shell scripts in Unix line endings on every machine, whatever
  `core.autocrlf` says, and `gradlew.bat` keeps its own. Tests that compare printed lines compare them with line feeds.
* The README says every command works the same with `gradlew.bat`, in Command Prompt or PowerShell.
* The Windows job leaves out the deck tools' own tests, which use shell scripts as stand-ins, with their coverage, and
  the voice's checks. They run on the Linux job.
* Production steps, the Kokoro voice and the voice review, may work on Windows, and the voice review does, but nothing
  requires it.

### Consequences

* Good, because a Windows laptop runs what a reader needs, and CI says so on every change.
* Good, because the database lessons run there too, with PostgreSQL started from jars
  ([Lessons start real services inside the test](0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md)).
* Bad, because every change waits for a second, slower CI job.
* Bad, because the deck tools' own tests don't run on Windows, so a fault only Windows shows in them is found by hand.

### Confirmation

The `windows` job in `.github/workflows/build.yml` runs `check` with `gradlew.bat`, and is a required check.

## Pros and Cons of the Options

### Everything on Windows

* Bad, because the voice runs on one machine that voices the decks, never inside a company, so requiring it on Windows
  costs work no reader benefits from.

### Only the lessons' examples

* Bad, because a reader inside a company also rebuilds and brands the decks, and those steps would break unseen.
