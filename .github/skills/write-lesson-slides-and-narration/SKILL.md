---
name: write-lesson-slides-and-narration
description: Write the story of a lesson deck - its intro and closing slides, its scenes' notes, and the narration the voice reads - so a newcomer understands what, why, when and how. Use when writing or improving a lesson's .slides.md, .narration.md or its scenes' notes.
---

# Writing a lesson deck's slides and narration

The viewer is an engineer who has never used the technique. Every deck tells the same story, so viewers always know
where they are. The mechanics of scenes and decks are in [make-a-lesson-deck](../make-a-lesson-deck/SKILL.md).

## Questions

A question the narration asks before answering it ("So, why do we even need mutation testing?") ends on a short,
open phrase, so the voice lifts at the end, and is followed by `[pause 1600ms]` before the answer. The voice can't be told to stress
a word (capitals and asterisks change nothing), so choose words that carry the stress: "why do we even need it?" puts
it on "need".

## The story, in order

Every lesson teaches an established external framework or library (JUnit, ArchUnit, PIT, WireMock and the like). Never
promote this repository's or the toolkit's own tools or process in a lesson: a deck about our own process is separate
work.

**Intro slides** (`media/<id>.slides.md`, `## intro:` headings). Start from the example, never from definitions:
a newcomer follows a concrete problem, and an abstract slide before it makes little sense.
1. **What the lesson covers,** at the start of the first slide's narration, before the problem: the technique, the
   framework, the problem it will show and how the framework fixes it, in two or three sentences, then `[pause 1s]`.
   "This lesson covers mutation testing, with PIT: a way to measure whether your tests would catch a bug, not just
   whether they ran each line. We'll see tests that run every line and still miss most bugs, and how PIT plants small
   bugs and counts the ones caught." Never open with a bare "Here is the problem". Vary the opening from the lessons
   beside it in the series: "In this lesson, we look at...", "This lesson covers...", "Let's look at...", "The next
   stop on the journey is...", "Here, we look at...", "We're going to look at...", "Our subject this time is...",
   "This time, the topic is...". Never "This lesson is about" in every deck.
2. **Our example**, in everyday terms, before anything refers to it: "a shop's discount rules: 5% off orders of £50 or
   more...". Never mention a class name before this slide has explained what it does.
3. **The problem, in the example:** what goes wrong today, in the example's own terms and numbers ("every run waits
   for the 2 slow tests"), and why that matters. Build on the example slide: never describe the example a second time.
4. **The fix**, in a sentence or two, with the technique's own term explained through the example where it first
   appears ("label the slow tests: JUnit calls the label a tag"). No separate "what we'll compare" slide: the
   scenes show today's code, the weak tests and the strong ones.
5. **How the tool works**, as it really looks: the annotation, the setting, the command, not a description of them.
6. **How we build**, the shared slide, `Include: how-we-build`. Never a scene, and never rewritten per lesson.

**Scenes** (`media/<id>.scenes`, narrated in `media/<id>.narration.md`, one item per scene):
1. **The build, one step per scene:** the version catalogue entry, adding the plugin or library, configuring it. Show
   each change in its context, not as a lone line: the whole `plugins { }`, `dependencies { }` or configuration block,
   and catalogue entries under their `[versions]` and `[libraries]` headers (`show <file> /pattern/`).
2. **The code under test, explained:** what each method takes and returns, and the rules it follows. Dwell on the
   code scenes, and only these: the code under test, the weak and strong tests and the fix. Walk through what the
   code on the slide does, in the order it reads, one idea a sentence, with `[pause 600ms]` between ideas, so a viewer
   can follow it. Say what each test sets up, what it checks, and what it misses. The build steps stay
   brief.
3. **The *weak* tests, and what is weak about each one** (checks only "more than zero", uses a value far from any
   boundary, checks nothing, checks something that is always true).
4. **The before run, live,** and what it reveals.
5. **The *strong* tests, and the difference:** exact values, both sides of every boundary. "A strong test fails when the
   code is wrong. A weak test passes anyway."
6. **The after run, live.**

**Closing slides** (`## closing:` headings):
1. **When to use it:** when in work on old code it helps, in the words of its stage's question
   ([the stages](../../../docs/decisions/0053-lessons-are-grouped-into-ten-stages-each-asking-one-question.md): for
   example, "before anyone trusts the tests we have now"), what to do next (for example, strengthen the tests until
   the tool is satisfied), and how it fits pull requests.
2. **Where it came from:** the idea's origin and the tool's history.
3. **Find out more:** URLs only on screen, drawn as links and never spoken: the tool's site, its build plugin, key
   papers, and this lesson's folder (`{lessons-repo}/tree/main/lessons/<id>`); never the toolkit, which lessons don't
   promote ([decision](../../../docs/decisions/0034-lessons-teach-established-external-frameworks.md)). Its last point
   names the exercise. Check each URL works.

## The slides file

```markdown
# Slides: <technique>

Sources: <where each fact was checked>

## intro: Our example: a shop's discount rules
- Orders of £50 or more get 5% off
- Loyal customers get 2% more on top
Say: Our example is a small piece of code from an online shop. It works out the discount on an order...

## closing: Find out more
- https://pitest.org — PIT's website, quick start and FAQ
Say: To find out more, start with PIT's website...
```

Every slide gets a picture (`Picture: <name>`) that says the same thing at a glance: a bug for mutations, scales for
comparing, a map for when to use it. Three or four short points per slide; the narration says more than the slide shows. A point that is a URL is drawn as
a link and never spoken.

## Test maps

When the lesson contrasts two tests of one system (a unit test and a black-box test, a slice test and an end-to-end
test), draw the system once as a test map and show each test's view on its own intro slide, before the code:
`Diagram: <view name>` in place of `Picture:`. A map shows the system's parts and calls, with a frame around what each
test treats as its subject, real code solid and stand-ins dashed. The map is drawn for you, by hand in look, the same
way in every lesson ([why](../../../docs/decisions/0042-test-maps-are-generated-from-a-text-file.md)).

Write it in `media/<id>.map`; the header of
[the black-box tests map](../../../lessons/black-box-tests/media/black-box-tests.map) lists every line:

```text
map The order service
caller   customer  "A customer"
code     taking    "OrderTaking"        "the order rules"
code     tables    "TodaysOrderTables"  "saves orders"
store    database  "Order database"
arrow customer -> taking
arrow taking -> tables
arrow tables -> database

view The unit test
caption The unit test builds the order rules itself. A list stands in for the code that saves orders.
stand-in test "Test code" for customer
stand-in list "A list" "keeps every order" for tables database
frame "Unit test" taking
```

- **Parts** are the classes a learner meets in the scenes, by their class names, each with a few words saying what it
  does; the kinds are caller, code, store, external, file and clock. Five or six parts at most, or the map gets small.
- **One view per test,** named as a slide says it ("The unit test"). The frame is named for the test; a stand-in
  replaces the parts the test never runs, so the bug sits inside one frame and outside the other. A
  `note` under a part marks the bug ("never commits").
- **The slide** around a map has two or three short points; the narration says what is inside the frame and what
  isn't, and why that decides which test finds the bug. The caption is one or two sentences of plain English.
- `checkLessonDecks` fails a map it can't read and a `Diagram:` naming a view the map doesn't have.

## Writing for the voice

Every language rule is in [GLOSSARY.md](../../../GLOSSARY.md): its words, its "Writing for the voice" rules and its
"Don't say" table, and the phrases the checks catch are in
[`lessons/_shared/dont-say.txt`](../../../lessons/_shared/dont-say.txt). Read them before writing. What follows is only
how to mark things up in a slides file.

- Pauses: `[pause 600ms]` to `[pause 1s]` between sentences on a slide that sets up the problem, after a question
  (`Why does it matter? [pause 1s]`), and before the closing sentence; a short pause each for lists of words such as
  given, when, then.
- Emphasis: in the narration, a short pause before the word lets it land:
  `Now, [pause 300ms] the weak tests.` Never capitals: the voice may spell them out.
- Numbers and symbols as words: "100 percent", "greater than or equal to 50"; years and product names go in
  [the pronunciation list](../../../lessons/_shared/pronunciations.txt) (`1978 = nineteen seventy-eight`).
- If the voice misreads a word ("lives" heard as "lies"), rephrase it rather than fight it.
- Name a line of code ("look at line 24") only if the scene shows it marked (`show ... --mark 24`, see
  [make-a-lesson-deck](../make-a-lesson-deck/SKILL.md)), and say what the line does as well as its number.
- Law and regulation: a US company's view first (the FTC, state privacy laws, HIPAA, PCI DSS), with UK and EU law
  alongside it, never on its own. Check each at its primary source.

## Scene notes

- `note` lines become the scene slide's points: short headlines for the scene, not the narration word for word.
- Plain English, following the toolkit's
  [GLOSSARY.md](https://github.com/fiftiesHousewife/under-test/blob/main/GLOSSARY.md); explain each industry term the
  first time.

## Facts

- Check every fact on a slide at its source (the tool's own site and FAQ, its release history on Maven Central, the
  original paper) and name the sources at the top of the slides file. Leave out anything you can't confirm, such as
  people's names a source doesn't give.
- Years of historical events are facts about the subject, and are fine; dates on the document itself are not.

## Before you finish: the review checklist

- **Words:** every slide and narration item read against [GLOSSARY.md](../../../GLOSSARY.md), "Writing for the voice"
  and "Don't say"; add any newly agreed phrase to [`dont-say.txt`](../../../lessons/_shared/dont-say.txt).
- **Story:** what the lesson covers, then the example once, then the problem, in the order above.
- **Shown, not told:** every library, setting, step or call the narration names is on a slide in a scene (the real
  file, its lines marked) or a code panel; the slides set up, the scenes show, and nothing is told twice.
- **No code in bullets:** at most one method or class name a bullet; more goes in a scene or a code panel.
- **Names aloud:** a slide whose heading names a technique or tool says that name in its narration too ("The answer
  is characterisation tests"): the listener may not be looking. Name the established term the code shows, such as
  dependency injection for passing dependencies in.
- **Overview slides:** each opens with the technique's name and what it is, then the question it answers, linked to
  the topic before ("With the old behaviour pinned down, we can turn to differential testing...").
- **Subjects:** established open-source frameworks only; never this repository's or the toolkit's own tools, process
  or plugins, and never a vendor's product or price.
- **Voice:** every changed slide listened to, on its lesson's page in [the voice review](../../../production/voice-review/README.md)
  (or its deck's **Edit voice**): emphasis, pauses and words put right by clicking, saved to the pronunciation list
  and the narration; then the batch voiced once.
- **Fit:** `./gradlew :lessons:video-tools:checkLessonDecks` passes: one narration item a scene, every slide has its
  clip, every live command its kept output, fitting one screen, and nothing on the don't-say list is said. The deck
  stays under ten minutes of narration. Code highlights (`--mark`) land on the lines the
  narration talks about, not on a brace or a blank line.
