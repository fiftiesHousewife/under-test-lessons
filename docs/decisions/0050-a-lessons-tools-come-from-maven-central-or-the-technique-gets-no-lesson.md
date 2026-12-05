---
status: accepted
decision-makers: Lessons maintainers
group: Using the lessons in a company
---

# A lesson's tools come from Maven Central, or the technique gets no lesson

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

The toolkit names a tool for each technique, and some of the best tools aren't Java libraries: pgTAP and utPLSQL run
inside the database, goss checks a machine, Keploy is a native program, and OpenJML, the TLA+ tools and JBMC come as
release zips from GitHub or as large downloads. Inside a company, a person can't install a native program or a hundred
megabytes from a website; what reaches their laptop comes through the company's repository manager
([Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md)). A lesson whose tool can't get
there can't be adopted. Which tools may a lesson use?

## Decision Drivers

* Every lesson runs inside a company, with only the JDK, Gradle and the repository manager
* A tool a lesson teaches is still maintained when a reader adopts it
* The series teaches what readers can use, not the best tool in the abstract

## Considered Options

* Only tools on Maven Central and actively maintained; a technique with none gets no lesson
* Any tool, with the lesson saying how to install it
* Any tool, with its download routed through the repository manager as a generic file

## Decision Outcome

Chosen: **a lesson's tools come from Maven Central and are actively maintained, with a release in about the last
year; a technique whose tools don't gets no lesson.** A native library bundled inside a jar from Maven Central is fine,
as embedded PostgreSQL's is. Release zips or jars only on GitHub, native programs and large downloads are out, however
good the tool. Before a lesson is planned, its tool's latest version and date are checked in Maven Central's metadata.

The catalogue marks such techniques dropped with the reason: database unit tests (pgTAP, utPLSQL), machine-state
checks (goss), and recording traffic with Keploy; formal verification uses KeY, from Maven Central, in place of
OpenJML, the TLA+ tools or JBMC.

### Consequences

* Good, because every lesson's tools reach a company's laptops the same way as any other library.
* Good, because a reader isn't taught a tool that has stopped being maintained.
* Bad, because some techniques the toolkit names have no lesson, and readers are pointed at the toolkit for them.
* Bad, because a good tool that later leaves Maven Central, or stops releasing, takes its lesson with it.

### Confirmation

Review checks each new lesson's libraries in `gradle/libs.versions.toml` against Maven Central, and the catalogue
gives every dropped technique its reason.

## Pros and Cons of the Options

### Any tool, with install steps

* Bad, because a person inside a company usually may not install a native program, so the lesson stops at its first
  step.

### Any tool, routed as a generic download

* Bad, because a company's repository manager may proxy Maven Central without proxying arbitrary websites, and a
  large download is refused or blocked.
