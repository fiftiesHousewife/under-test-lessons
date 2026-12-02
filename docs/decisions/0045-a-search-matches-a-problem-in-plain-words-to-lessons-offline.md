---
status: accepted
decision-makers: Lessons maintainers
group: Finding lessons
---

# A search matches a problem, in plain words, to the lessons that help, on the published site and offline

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

A reader arrives with a problem, not a technique's name: "our tests pass one at a time and fail together", "this
class can't be tested", "the build takes forty minutes". The published site offers two ways in today: the ten stages
on the home page, and the table of every lesson, whose Find box matches words in a lesson's row. Both expect the
reader to know what to look for. Neither takes a problem in the reader's own words and says which lessons fit, and
why.

The search must also work where the lessons are used most: inside a company, from the company's own copy of the site,
with nothing sent to an outside service.

## Decision Drivers

* A reader types a problem in their own words and sees the lessons that fit, each with the reason it was chosen
* It runs on the published site, as plain files, inside a company, with no outside service and no download at search
  time
* Tools are Java Gradle tasks, and libraries come from Maven Central
  ([tools are Java Gradle tasks](0036-tools-are-java-gradle-tasks-and-python-only-serves-the-voice.md))
* What it knows stays true as lessons change: built from the lessons' own files, and checked by the build
* Small enough to keep: no model to host, version or explain

## Considered Options

1. **A word index with each lesson's problems written down.** Each lesson lists the problems it solves, in the words
   people use ("tests pass alone and fail together"). The publish step builds a small index from those, the lesson's
   title and question, its tools, and the toolkit technique's "needed when" lines, and the page matches the reader's
   words against it in the browser.
2. **Matching by meaning, with a language model.** Each lesson's text is turned into numbers that capture its meaning,
   and so is the reader's question, in the browser, so "my build is slow" finds "tests tagged slow" with no shared
   words.
3. **A guided chooser.** No typing: a few questions in turn ("Is the trouble in the tests, or the code?"), each answer
   narrowing the lessons.

## Decision Outcome

Chosen: **option 1, a word index with each lesson's problems written down.** It meets every driver, and the written
problems are what make it good: matching is simple, but it matches the reader's words against sentences written to
sound like the reader.

### How it works

* **Each lesson says the problems it solves.** A `problems:` list in each `lesson.yaml`, three to six short sentences
  in a reader's words, such as "a test passes alone and fails with the others" for JUnit extensions. The lesson checks
  fail on a lesson without one.
* **The publish step builds the index.** `publishDecks` (Java, as now) gathers, for each lesson, its problems, title,
  question, stage, tools, and its toolkit technique's "needed when" lines, and writes them as one small JSON file
  beside the pages. No new library: it reads YAML as the lesson checks already do.
* **The page matches in the browser.** A search box on the home page and the lessons table. It splits the reader's
  words, drops the most common ones, matches the rest against each lesson, weighting a hit in a problem sentence most,
  then the title and question, then the rest, and treats a short list of everyday words as the same ("slow" and
  "long", "flaky" and "intermittent"; the list lives in one file the build checks).
* **Each result says why.** Under each lesson, the problem sentence or line that matched, with the matched words
  marked, and the lesson's stage and level.
* **When nothing matches,** it says so, and offers the ten stages, never an empty page.
* **It's tested.** A table of example questions and the lesson each must find first (for example "tests depend on the
  order they run in" finds JUnit extensions) runs in `./gradlew check`, against the built index, so a change to a
  lesson that breaks a search fails the build.

### Consequences

* Good: works offline and inside a company, as plain files; nothing to host or download.
* Good: the problem lists are useful beyond search: the README and the deck's opening slide can show them.
* Good: the example-question tests say plainly what the search can and can't find.
* Bad: writing the problem lists for 44 lessons is the main work, and they need care to sound like readers.
* Bad: it finds words, not meaning: a question that shares no word with any problem, title or synonym finds nothing.
  The synonym list and the "nothing matched" stages soften this; they don't remove it.

## Pros and Cons of the Options

### A word index with each lesson's problems written down

* Good, because it runs anywhere, offline, and fast, and is small enough to read in one sitting.
* Good, because its results can say exactly why each lesson was chosen.
* Bad, because a reader's words must meet the written ones, or a synonym.

### Matching by meaning, with a language model

* Good, because it finds lessons with no shared words.
* Bad, because the reader's question must be turned into numbers in the browser: that needs a model of tens of
  megabytes, downloaded from outside the company or packaged into the site, and a JavaScript library from npm. Both
  go against the rules on tools and downloads.
* Bad, because it can't say why it chose a lesson in words a reader trusts.

### A guided chooser

* Good, because no wording can miss.
* Bad, because a reader with a clear problem must still answer questions in turn, and the question tree must be kept
  up to date by hand as lessons change.

## More Information

* The backlog item: a search that helps people find the right technique.
* The ten stages on the home page, and the table of every lesson, stay as they are; the search is a third way in.
* First step if accepted: write the problem lists for a handful of lessons, with their example questions, and try the
  search on them before writing the rest.
