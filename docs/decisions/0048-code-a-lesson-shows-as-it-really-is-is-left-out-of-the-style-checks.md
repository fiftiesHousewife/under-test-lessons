---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# Code a lesson shows as it really is is left out of the style checks

**Decided by:** Lessons maintainers · **Status:** accepted · **Updates:**
[Lesson code meets the toolkit's full quality checks](0010-lesson-code-meets-the-toolkits-full-quality-checks.md)

## Context and Problem Statement

Every lesson shows code that is meant to be weak: today's code with its fault, an old system's code as it was written,
and weak tests that pass anyway. The quality checks hold all lesson code to strict rules: short methods, low complexity,
an `assertAll` around several assertions, no field comments. When the lessons moved to the stricter
[published plugin](0047-lessons-apply-the-published-java-conventions-plugin.md), its checks found hundreds of breaches,
many in this code. Fixing that code would remove the very fault each lesson teaches. How is code a lesson shows on
purpose held to the rules?

## Decision Drivers

* Code a lesson shows looks the way such code really looks, on the slide and in the file
* Nothing on a slide is there only to quiet a tool
* Every other line of lesson code meets the full checks

## Considered Options

* Leave the files of shown code out of the style checks, by path and name, in one setting
* Suppress each finding where it occurs, with an annotation or a comment
* Fix the shown code to meet the rules

## Decision Outcome

Chosen: **the files of shown code are left out of Checkstyle and PMD, listed in one setting**,
`underTest.codeStyleExcludes` in `gradle.properties`: every `today/` and `legacy/` folder, and the weak tests and old
classes by name. Coverage leaves `today/` out too, as each lesson's build file says. The fixed code, the strong tests
and every tool meet the full checks.

### Consequences

* Good, because the code on a slide is the code in the file, with no suppressions to explain.
* Good, because one setting lists every file left out, and a reviewer reads it in one place.
* Bad, because a weak test or an old class outside `today/` and `legacy/` must be added to the setting by name, and a
  file left out by mistake hides real breaches.

### Confirmation

`./gradlew check` runs Checkstyle and PMD on every file the setting doesn't name; review keeps the setting to code a
lesson shows on purpose.

## Pros and Cons of the Options

### Suppress each finding where it occurs

* Good, because each exception sits beside the code it excuses.
* Bad, because the annotations and comments would show on the slides, and distract from the fault.

### Fix the shown code

* Bad, because it removes the fault the lesson exists to show.
