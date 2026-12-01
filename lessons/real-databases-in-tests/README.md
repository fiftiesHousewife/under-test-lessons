# Real databases in tests

**Test queries on the database production uses, started by the test itself.**

Databases differ in sorting, dates, text, locking and the SQL they accept, so a test on an in-memory database checks a
different program. [Embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres) is a library that ships the
PostgreSQL server in jars: the test starts a real PostgreSQL on a free port, uses it, and stops it afterwards. It needs
no Docker and no install, and if PostgreSQL can't start, the test fails rather than quietly skipping.

## Run the example

Every test runs on any machine with a JDK, inside a company too: PostgreSQL comes from jars, fetched like any other
library (see [Using the lessons inside a company](../../docs/using-inside-a-company.md)). Apple silicon Macs get their
own build of PostgreSQL from one more test dependency; other machines get theirs by default.

```bash
./gradlew :lessons:real-databases-in-tests:test -Pcode=today   # today's query: H2 passes; on PostgreSQL the test fails: Cy comes first, not Bob
./gradlew :lessons:real-databases-in-tests:test                # NULLS FIRST: both databases put Bob first, and all 3 tests pass
```

The example picks who sales should call first: customers who never ordered, then those who ordered longest ago.
[`CustomerRepository`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/database/CustomerRepository.java)
holds today's query (`ORDER BY last_order`) and the fixed one (`ORDER BY last_order NULLS FIRST`). `NULLS FIRST` is
standard SQL that PostgreSQL, H2 and Oracle support; MySQL and SQL Server don't, and there
`ORDER BY CASE WHEN last_order IS NULL THEN 0 ELSE 1 END, last_order` does the same.

- [`InMemoryDatabaseTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/database/InMemoryDatabaseTest.java)
  is the "before": on H2, nulls sort first, so today's query passes.
- [`RealPostgresTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/database/RealPostgresTest.java)
  is the "after": the test starts real PostgreSQL, where nulls sort last, and the test fails.
- Both start from the same customers,
  [`ThreeCustomers`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/database/ThreeCustomers.java).

## Your database isn't PostgreSQL

Older code often runs on Oracle, SQL Server or DB2. Their SQL dialects, sorting, dates, locking and built-in functions
differ, and no library starts their servers inside a test as embedded PostgreSQL does for PostgreSQL.

- **What embedded PostgreSQL can stand in for:** standard SQL, transactions, constraints, and much of what an
  in-memory database gets wrong. Not one vendor's own dialect or behaviour.
- **H2's compatibility modes** (`MODE=Oracle`, `MODE=MSSQLServer`, `MODE=DB2` on the database's address) accept much of
  that database's syntax, but [H2's documentation](https://www.h2database.com/html/features.html#compatibility) says
  only a small part of the differences between databases is copied. Good for catching typos; not for proving the SQL
  works.
- **Four routes to the real database,** each with its cost:
  - **A container,** where the company allows containers: [Testcontainers](https://testcontainers.com) starts one for
    each test run. Needs a container runtime on every machine that runs the tests.
  - **Installed on the developer's PC,** from a free edition: Oracle Database Free (under the Oracle Free Use Terms and
    Conditions, limited to 2 CPUs, 2 GB of memory and 12 GB of data; named Oracle AI Database Free in Oracle's latest
    release) or SQL Server Developer edition (licensed for development and test, not production). Inside a company these
    usually can't be downloaded from the internet, but IT can package them securely for installation, like any
    approved software. A large install on every laptop.
  - **A shared test database** the company provides, with a schema (a private set of tables) for each developer or each
    CI run. Needs the database to be reachable, and the data tests leave behind cleared.
  - **Tests against the real database only in CI.** The cheapest to set up; a problem shows only after a push.

## Exercise

H2 can be told to sort nulls as PostgreSQL does. That copies one difference you already know about; only the real
database finds the ones you don't.

1. Add a test class beside [`InMemoryDatabaseTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/database/InMemoryDatabaseTest.java)
   whose H2 address ends `;DEFAULT_NULL_ORDERING=HIGH`, PostgreSQL's way: nulls last in ascending order.
2. Add a customer who ordered and one who never did, and expect the one who never ordered to come first, with the
   query [`Queries`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/database/Queries.java) picks.
3. Compare with the answer, [`PostgresNullOrderingAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/database/answer/PostgresNullOrderingAnswerTest.java),
   which runs against today's query with:

```bash
./gradlew :lessons:real-databases-in-tests:test -Pcode=answer   # today's query: 2 of 3 tests fail, PostgreSQL's and the answer's: H2 sorting nulls as PostgreSQL does puts Dee before Eve, who never ordered
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/real-databases-in-tests.html) (its source is [`media/real-databases-in-tests.deck.html`](media/real-databases-in-tests.deck.html)). Arrow keys
  move between slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **For every query, stored procedure and schema change** production depends on.
- **Keep quick tests with fakes** for logic that doesn't depend on the database.
- **Choose by four things:** how fast the tests run, how true their result is, what they cost to set up, and what the
  company allows.
- **A clear default:** embedded PostgreSQL for most database tests (or an in-memory database where the code uses only
  plain SQL), plus the real vendor database, by whichever route above the company allows, for the queries that depend
  on its dialect.
- **Keep those vendor tests apart,** with a JUnit tag or a source set of their own, and run them where the real
  database exists, such as CI. There, a missing database fails them, loudly: a test that quietly skips hides the
  problem, and the build looks green with nothing tested.

## If your route is a container: Docker or Kubernetes in CI

Where a team takes the container route, only where the containers run changes, and that depends on the CI platform
(the toolkit's guide, [How CI runs container tests for each kind of CI platform](https://github.com/fiftiesHousewife/under-test/blob/main/decision-guides/0020-how-ci-runs-container-tests-for-each-kind-of-ci-platform.md)).

- **CI on virtual machines usually has Docker,** and Testcontainers finds it with nothing to set. GitHub's Ubuntu
  runners list Docker among their tools.
- **CI built on Kubernetes,** such as OpenShift or Tekton, usually has no Docker daemon in its build pods. Image build
  tools such as Buildah or Kaniko build images; they don't run the containers tests need. Two ways to run them:
  - [kubedock](https://github.com/joyrex2001/kubedock) runs each test container as a pod. Start `kubedock server`
    beside the tests, for example as a sidecar in a Tekton pipeline; it serves Docker's API on port 2475, so the tests
    set `DOCKER_HOST=tcp://127.0.0.1:2475`. Its README also sets `TESTCONTAINERS_RYUK_DISABLED=true`, since kubedock
    removes the pods it made itself (after 60 minutes, by default). It needs permission to create pods.
  - Rootless Podman inside the build pod, through its Docker-compatible socket: as
    [Testcontainers' guide](https://java.testcontainers.org/supported_docker_environment/) says, set
    `DOCKER_HOST=unix://${XDG_RUNTIME_DIR}/podman/podman.sock` and `TESTCONTAINERS_RYUK_DISABLED=true`. The pod's
    settings need the platform and security owners' approval.

Neither changes the test code. Record the choice in the organisation's own decision record.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |
| H2 | 2.2.224 | the current version |

AssertJ, the PostgreSQL driver and embedded PostgreSQL (built for Java 8) run on Java 8 as they are.

## Find out more

- [Embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres), with how to add it to a build
- H2's [compatibility modes](https://www.h2database.com/html/features.html#compatibility), and their limits
- [Testcontainers](https://testcontainers.com), where containers are allowed
- The toolkit's [testcontainers technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/testcontainers/technique.yaml)
  and its decision guide, [tests are split by what they need](https://github.com/fiftiesHousewife/under-test/blob/main/decision-guides/0019-tests-are-split-by-what-they-need-local-tests-and-container-tests.md)
- Why the lessons start real services inside the test: [the decision](../../docs/decisions/0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md)
