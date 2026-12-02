# Database changes with Liquibase

**Apply every database change to the real database in a test, before it reaches production.**

A database changelog is the database's history, one change at a time; [Liquibase](https://docs.liquibase.com)
applies the changes each database hasn't had yet. A change that only ever ran on the developers' in-memory database
can fail in production, part way through a release, on real data. A test that applies the whole changelog to a fresh
PostgreSQL, started by the test itself from [embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres), finds out
first: the library ships the PostgreSQL server in jars, so it needs no Docker and no install, and if PostgreSQL can't
start, the test fails rather than quietly skipping.

## Run the example

Every test runs on any machine with a JDK, inside a company too: PostgreSQL comes from jars, fetched like any other
library (see [Using the lessons inside a company](../../docs/using-inside-a-company.md)). Apple silicon Macs get their
own build of PostgreSQL from one more test dependency; other machines get theirs by default.

```bash
./gradlew :lessons:database-changes-with-liquibase:test -Pcode=today   # H2 applies it; PostgreSQL refuses it: type "tinyint" does not exist
./gradlew :lessons:database-changes-with-liquibase:test                # the Liquibase change applies on both databases, and all 4 tests pass
```

The example adds a loyalty level to each customer.

- [Today's changelog](example/src/main/resources/db/changelog-today.yaml) writes the change as raw SQL with `TINYINT`,
  which H2 accepts and PostgreSQL does not have.
- [The fixed changelog](example/src/main/resources/db/changelog.yaml) uses a Liquibase `addColumn` change, which
  Liquibase turns into `SMALLINT` on PostgreSQL.
- [`InMemoryChangesTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/liquibase/InMemoryChangesTest.java)
  is the "before": every change applies on H2.
- [`RealPostgresChangesTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/liquibase/RealPostgresChangesTest.java)
  is the "after": the test starts real PostgreSQL, which refuses today's change.
- The lesson changes the change set in place, so today's and the fixed version can be compared. On a
  database that already ran today's version, Liquibase would refuse the edited change set (its checksum
  differs): ship a fix as a new change set instead.

## Exercise

With no database at all, Liquibase can write out the SQL it would send PostgreSQL, from an offline connection that only
names the database.

1. Add a test class beside [`InMemoryChangesTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/liquibase/InMemoryChangesTest.java)
   that opens Liquibase's `OfflineConnection` with the address `offline:postgresql`, and writes the update's SQL to a
   `ByteArrayOutputStream` for the changelog [`Changelogs`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/liquibase/Changelogs.java) picks.
2. Find the line that adds `loyalty_level`, and expect a type PostgreSQL has, `SMALLINT`.
3. Compare with the answer, [`PostgresSqlAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/liquibase/answer/PostgresSqlAnswerTest.java),
   which runs against today's changelog with:

```bash
./gradlew :lessons:database-changes-with-liquibase:test -Pcode=answer   # today's changelog: 2 of 4 tests fail, PostgreSQL's and the answer's: PostgreSQL would be sent TINYINT, as the raw SQL says
```

It writes out the SQL only: the real database is still the only way to know PostgreSQL takes it.

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/database-changes-with-liquibase.html) (its source is [`media/database-changes-with-liquibase.deck.html`](media/database-changes-with-liquibase.deck.html)). Arrow keys
  move between slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **Every change, every time:** apply the whole changelog to a fresh real database in the build.
- **Prefer Liquibase changes to raw SQL;** test any raw SQL on every database you run.
- **Check the licence:** Liquibase 5 uses the Functional Source License (FSL-1.1-ALv2), which becomes Apache 2.0 after
  two years; confirm your company accepts it. Flyway works the same way.
- **Production isn't PostgreSQL?** Apply the changelog to the database you really run, by whichever route your
  company allows: [Real databases in tests](../real-databases-in-tests/README.md#your-database-isnt-postgresql) weighs
  them. Where containers are allowed, [Testcontainers](https://testcontainers.com) starts one for each run.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |
| H2 | 2.2.224 | the current version |
| Liquibase | 4.33 | 4.33 |

AssertJ, the PostgreSQL driver and embedded PostgreSQL (built for Java 8) run on Java 8 as they are.

## Find out more

- [Liquibase documentation](https://docs.liquibase.com)
- [Embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres), with how to add it to a build
- [Real databases in tests](../real-databases-in-tests/README.md), the set-up this lesson reuses, and the routes to a
  database that isn't PostgreSQL
