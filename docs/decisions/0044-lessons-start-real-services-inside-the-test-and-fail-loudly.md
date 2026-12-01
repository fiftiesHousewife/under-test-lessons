---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# Lessons start real services inside the test, and fail loudly

**Decided by:** Lessons maintainers · **Status:** accepted · **Replaces:**
[Container tests skip without a container runtime, and must run in CI](0016-container-tests-skip-without-a-container-runtime-and-must-run-in-ci.md)

## Context and Problem Statement

Two lessons started PostgreSQL with Testcontainers: [real databases in tests](../../lessons/real-databases-in-tests/README.md)
and [database changes with Liquibase](../../lessons/database-changes-with-liquibase/README.md). Their tests lived in an
`integrationTest` suite that skipped itself without a container runtime
([the decision this replaces](0016-container-tests-skip-without-a-container-runtime-and-must-run-in-ci.md)). Inside
companies, a container runtime on a developer's machine is rarely allowed, so on most readers' machines
the lessons' main test skipped, and the build looked green with nothing tested. A test that should have failed with no
Docker passed quietly instead. [Black-box tests of a whole application](../../lessons/black-box-tests/README.md) showed
another way: it starts real PostgreSQL inside the test from [embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres),
a library that ships the server in jars.

## Decision Drivers

* Every lesson runs, and proves what it teaches, on a company laptop with only a JDK and the repository manager
* A test that can't start what it needs fails, loudly; nothing skips
* Lessons show the real database where its behaviour is the point
* Teams whose production database is Oracle, SQL Server or DB2 get an honest answer for theirs

## Considered Options

* Real services started inside the test from libraries in the repository manager (embedded PostgreSQL); no Docker; a
  failure to start fails the test
* Testcontainers, skipping without a container runtime and failing only in CI (the decision this replaces)
* Testcontainers, failing everywhere without a container runtime

## Decision Outcome

Chosen: **lessons start real services inside the test, from libraries on Maven Central, and fail loudly.**

* A lesson that needs a real database starts it inside the test, from a library fetched like any other: embedded
  PostgreSQL, whose binaries come through the company's repository manager. The version catalogue holds the library,
  its binaries BOM (the PostgreSQL version) and the Apple-silicon binaries; other machines get theirs by default.
* No lesson needs Docker or any container runtime. Tests that start a database sit in the ordinary `test` suite, are
  counted in coverage, and never skip: if PostgreSQL can't start, the test fails with the reason.
* Testcontainers stays in the decks only as the option where a company allows containers, never as the main tool.
* A team that needs its real vendor database uses one of the routes
  [real databases in tests](../../lessons/real-databases-in-tests/README.md#your-database-isnt-postgresql) weighs: a
  container where allowed, the vendor's free developer edition installed on the PC (packaged by IT), a shared test
  database with a schema for each developer or run, or the real database only in CI. Those few tests are kept apart,
  by a tag or a source set, run where the database exists, and fail there when it's missing.

### Consequences

* Good, because every lesson's tests run, and mean something, on any machine with a JDK, inside a company too.
* Good, because a missing database can't pass for a working one.
* Good, because CI needs nothing more than a JDK, and the Windows job runs the database lessons too.
* Bad, because embedded PostgreSQL is PostgreSQL only: it stands in for no vendor's own dialect, which the lessons
  say, with the routes to the real thing.
* Bad, because the binaries are large jars, one per operating system, which the repository manager must carry.
* Neutral, because a machine that forbids starting a local process with shared memory (some sandboxes) can't run the
  database tests: they fail there, as they should, and say why.

### Confirmation

The two database lessons' builds use no Testcontainers library and have no `integrationTest` sources; their tests run
in `test`, and their kept outputs show PostgreSQL's result on every run. The version catalogue holds no Testcontainers
entry while no lesson uses one.

## Pros and Cons of the Options

### Testcontainers, skipping without a container runtime

* Good, because the image is the official PostgreSQL, and other services have modules too.
* Bad, because on most company laptops the lesson's main test skips, and the skip reads as a pass.

### Testcontainers, failing without a container runtime

* Good, because nobody misses the failure.
* Bad, because the lessons fail on most company laptops, for a reason they can't fix.

## More Information

* [Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md)
* [Using the lessons inside a company](../using-inside-a-company.md)
