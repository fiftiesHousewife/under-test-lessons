# Backlog

Open work for this repository, generated from the issue tracker by [under-test's backlog importer](https://github.com/fiftiesHousewife/under-test/blob/main/tools/backlog-import/README.md) after each import. Do not edit by hand.

Ordered by horizon (now, next, later), then items that are ready before items waiting on others.

## [Every lesson has a finished deck: voiced, with its live runs as clips, and published](https://github.com/fiftiesHousewife/under-test-lessons/issues/1)

| | Item | Type | Owner | Done by | Waiting on |
|---|---|---|---|---|---|
| #2 | [Review every lesson's deck, with its voice and clips](https://github.com/fiftiesHousewife/under-test-lessons/issues/2) | deliverable | Lessons Owner | person | – |
| #10 | [Different people on the slides in different lessons](https://github.com/fiftiesHousewife/under-test-lessons/issues/10) | deliverable | Lessons Owner | ai | – |

## [The planned lessons are built, in the catalogue's order](https://github.com/fiftiesHousewife/under-test-lessons/issues/13)

| | Item | Type | Owner | Done by | Waiting on |
|---|---|---|---|---|---|
| #115 | [Lesson: checks after release](https://github.com/fiftiesHousewife/under-test-lessons/issues/115) | deliverable | Lessons Owner | ai | – |
| #33 | [Lesson: testing shell scripts from JUnit, with stand-in commands](https://github.com/fiftiesHousewife/under-test-lessons/issues/33) | deliverable | Lessons Owner | ai | – |
| #36 | [Lesson: server-rendered pages checked through the browser](https://github.com/fiftiesHousewife/under-test-lessons/issues/36) | deliverable | Lessons Owner | ai | – |

## [The lessons follow the toolkit's rules and use the tools it names](https://github.com/fiftiesHousewife/under-test-lessons/issues/37)

| | Item | Type | Owner | Done by | Waiting on |
|---|---|---|---|---|---|
| #102 | [The masking lesson says what the EDPS v SRB ruling does and doesn't change](https://github.com/fiftiesHousewife/under-test-lessons/issues/102) | deliverable | Lessons Owner | person | – |

## [People find the lesson they need, and know what to do next](https://github.com/fiftiesHousewife/under-test-lessons/issues/44)

| | Item | Type | Owner | Done by | Waiting on |
|---|---|---|---|---|---|
| #45 | [A search that helps people find the right technique](https://github.com/fiftiesHousewife/under-test-lessons/issues/45) | deliverable | Lessons Owner | ai | – |

## [This repo keeps itself in order: its checks, sync, CI and tools](https://github.com/fiftiesHousewife/under-test-lessons/issues/51)

| | Item | Type | Owner | Done by | Waiting on |
|---|---|---|---|---|---|
| #118 | [The Python the voice needs has its own checks](https://github.com/fiftiesHousewife/under-test-lessons/issues/118) | deliverable | Lessons Owner | ai | – |

## Dropped

Work decided against, kept in the backlog file as a record.

- [Deck clips record only the scenes that changed, in one session per lesson](https://github.com/fiftiesHousewife/under-test-lessons/issues/113): Dropped: decks play live runs from casts, kept by the capture step, not recorded clips (decision 0035).
- [Large hand-drawn objects on the slides about the subject](https://github.com/fiftiesHousewife/under-test-lessons/issues/9): Dropped: like the objects in the speech bubble, it needs drawn objects from a source the repo's rules rule out.
- [Lesson: AI-drafted tests, judged by mutation testing](https://github.com/fiftiesHousewife/under-test-lessons/issues/108): Dropped: judging tests from any source, AI included, is what the mutation testing lesson already teaches, and AI-drafted tests aren't a testing technique of their own.
- [Lesson: recording current behaviour from real traffic, with Keploy](https://github.com/fiftiesHousewife/under-test-lessons/issues/58): Dropped: Keploy is a native install, not on Maven Central, and partly closed source, against the rule that tools come from Maven Central. Before: hand-written approval tests miss calls the service makes. After: keploy record -c "java -jar app.jar", run once, gives test cases and stand-ins; keploy test replays them against today's code and a changed one. Keploy runs natively on Windows and Apple-silicon macOS as an ordinary user, with no admin rights, WSL or Docker; there it fully understands HTTP and HTTPS, MySQL and MongoDB, while PostgreSQL, Redis and Kafka are captured only as raw bytes. Its core is Apache-2.0, but some protocol components aren't open source. Inside a company its binary comes through the company's own copy (see Every lesson works inside a company). Removing personal data follows the toolkit's research report on capturing and masking black-box data. Waits on the toolkit's keploy-trial-on-a-pilot-application item.
- [Lesson: AI-written tests that pass the acceptance check](https://github.com/fiftiesHousewife/under-test-lessons/issues/32): Dropped: judging tests from any source, AI included, is what the mutation testing lesson teaches; AI-written tests aren't a technique of their own. Waits for the toolkit's acceptance check.
- [Lesson: checking what batch scripts write](https://github.com/fiftiesHousewife/under-test-lessons/issues/34): Dropped: folded into the one script-testing lesson, which checks what a script writes from JUnit.
- [Lesson: running script tests in CI](https://github.com/fiftiesHousewife/under-test-lessons/issues/35): Dropped: folded into the one script-testing lesson; tests run from JUnit run in CI like any other.
- [Lessons for the tools the toolkit names that none uses yet](https://github.com/fiftiesHousewife/under-test-lessons/issues/42): Dropped: the lessons owner discarded the toolkit items. OpenRewrite for replacing hard-wired dependencies, Randoop, pgTAP or utPLSQL, goss, bats-core and bats-file.
- [Lesson examples get the toolkit's assessment files and connection lists](https://github.com/fiftiesHousewife/under-test-lessons/issues/43): Dropped: the lessons owner discarded the toolkit items. Once the toolkit has schemas for them.
- [Learning paths by role](https://github.com/fiftiesHousewife/under-test-lessons/issues/47): Dropped: the lessons owner doesn't want learning paths by role.
- [CI proves the inside copy builds with only a company's Maven repository](https://github.com/fiftiesHousewife/under-test-lessons/issues/70): Dropped: the lessons owner doesn't want this CI job.
- [Slides about a thing show it drawn in the speech bubble](https://github.com/fiftiesHousewife/under-test-lessons/issues/99): Dropped: its plan needs a Node script and icons from npm, against the rules that tools are Java and come from Maven Central.
- [Diagrams are drawn in Excalidraw and exported in the build](https://github.com/fiftiesHousewife/under-test-lessons/issues/100): Dropped: decision 0042 replaced it; test maps are generated from a text file, hand-drawn in look, in every lesson.
- [Render every lesson's video in the black-and-white look](https://github.com/fiftiesHousewife/under-test-lessons/issues/3): Overtaken: the voiced decks, with their live runs as clips, replace each lesson's full video.
- [Render videos in CI and publish them with each release](https://github.com/fiftiesHousewife/under-test-lessons/issues/12): Overtaken: the voiced decks, with their live runs as clips, replace each lesson's full video.
- [Lesson: the overview's video, from its slides](https://github.com/fiftiesHousewife/under-test-lessons/issues/15): Overtaken: the voiced decks, with their live runs as clips, replace each lesson's full video.
- [Slides-only videos: a lesson whose video is its slides and their narration](https://github.com/fiftiesHousewife/under-test-lessons/issues/16): Overtaken: the voiced decks, with their live runs as clips, replace each lesson's full video.
- [Automatic rebranding of each release's videos](https://github.com/fiftiesHousewife/under-test-lessons/issues/50): Overtaken: the voiced decks, with their live runs as clips, replace each lesson's full video.
- [Publish each lesson's video as a release asset, with a manifest](https://github.com/fiftiesHousewife/under-test-lessons/issues/66): Overtaken: the voiced decks, with their live runs as clips, replace each lesson's full video.
