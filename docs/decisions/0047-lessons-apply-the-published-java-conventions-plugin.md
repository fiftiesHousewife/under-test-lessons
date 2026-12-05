---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# Lessons apply the published java-conventions plugin

**Decided by:** Lessons maintainers · **Status:** accepted · **Replaces:**
[Build rules are copied into build-logic as convention plugins](0009-build-rules-are-copied-into-build-logic-as-convention-plugins.md)

## Context and Problem Statement

Every lesson is its own Gradle project with the same Java version, quality checks and test set-up. The rules began as a
copy of the toolkit's convention plugins in this repo's `build-logic`, because nothing was published then. The toolkit,
the airgap agent and these lessons each kept their own copy, and the copies drifted: a fix or a stricter rule made in
one repo reached the others only by hand, if at all. The rules have since been published as a Gradle plugin,
[java-conventions](https://github.com/fiftiesHousewife/under-test-java-conventions). Where should the lessons' rules
come from?

## Decision Drivers

* One set of rules for every repo, kept and released in one place
* A clone and `./gradlew check` still build the lessons, inside a company too, through its repository manager
* Each project's build file shows the one plugin that sets it up

## Considered Options

* Apply the published java-conventions plugin in every project
* Keep the copy in `build-logic`, brought into step by hand
* Apply the published plugin through a small lesson plugin of the lessons' own

## Decision Outcome

Chosen: **every project applies the published java-conventions plugin**, at the version in
[`gradle/libs.versions.toml`](../../gradle/libs.versions.toml), and `build-logic` is gone. A fix or a stricter rule
reaches the lessons by raising that one version. The lessons' own settings for the plugin are in `gradle.properties`.

A lesson plugin of the lessons' own was tried first, for the test reporting and integration tests the published plugin
lacked then; once the plugin listed each test, ran integration tests and summarised them, it had nothing left to do.

### Consequences

* Good, because the toolkit, the airgap agent and the lessons build to the same rules, and none drifts.
* Good, because each lesson's build file applies one plugin, by its id, and nothing more.
* Bad, because the lessons need the plugin from the Gradle Plugin Portal and Maven Central: inside a company, its
  repository manager proxies both ([Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md)).
* Bad, because a new version of the plugin can bring stricter rules that fail lessons until they're brought up to them,
  as the first move did with about 450 breaches. Code a lesson shows as it really is was left out of the checks then.

### Confirmation

Every project's `build.gradle.kts` applies `alias(libs.plugins.java.conventions)`; there is no `build-logic`, and
`./gradlew check` runs the plugin's checks on every project.

## Pros and Cons of the Options

### The copy in build-logic, by hand

* Good, because the repo needs no published plugin.
* Bad, because the copies in each repo drift apart, which is the problem this record solves.

### A lesson plugin applying the published one

* Good, because the lessons could add what the published plugin lacked.
* Bad, because once the plugin had those things, it was one more layer with nothing in it.
