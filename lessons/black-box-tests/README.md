# Black-box tests of a whole application

**Start the application as it ships, on the database it really uses, drive it only through what it receives, stand
in only for other teams' services, and check what comes out: the answers, the calls it makes, and the rows it writes.**

Unit tests replace an application's edges with stand-ins, and the edges are where old applications break: the wiring
in the entry point, the settings, the SQL, the web addresses, the transactions. A black-box test starts the whole
application from its own entry point, with test settings, and knows nothing about the classes inside. The application
is the box, and all of it runs real, its own database included: here real PostgreSQL, started by the test itself from
[embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres), a library that ships the PostgreSQL server in jars,
so it needs no Docker and no install. The test sends real requests
([REST Assured](https://rest-assured.io)), and stands in only for what belongs to another team: the services the
application calls, which a test can't start or control ([WireMock](https://wiremock.org), which also keeps every
request it receives). An end-to-end test would use those real services too: slower, harder to set up, and failing for
reasons outside your code. Because a black-box test needs no change inside, it is often the first test an untested
application gets. It is the approach behind [outside-in HTTP tests](../outside-in-http-tests/README.md),
[batch file-in, file-out](../batch-file-in-file-out/README.md) and
[characterisation tests](../characterisation-tests/README.md), put together for one whole application.

## Run the example

Every test runs on any machine with a JDK, inside a company too: PostgreSQL comes from jars, fetched like any other
library (see [Using the lessons inside a company](../../docs/using-inside-a-company.md)). Apple
silicon Macs get their own build of PostgreSQL from one more test dependency; other machines get theirs by default.

```bash
./gradlew :lessons:black-box-tests:test -Pcode=today   # today's code: only the black-box test of a placed order fails: PostgreSQL kept no rows
./gradlew :lessons:black-box-tests:test                # the fix: all 5 tests pass
```

The example is a shop's order service, run on the JDK's own small web server. A customer posts an order to
`/orders`; the service asks the warehouse's web service to put the stock aside (`POST /reservations`), keeps the
order in its database as 2 rows (the order, and its line), and answers `201 Created` with the order's id, or
`409 Conflict` when the warehouse is short of stock. Its entry point,
[`OrderService`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/blackbox/fixed/OrderService.java), reads a settings file (port, database address, warehouse address);
the test writes its own settings file, with the test's own PostgreSQL and WireMock's address, and starts the service
through the same entry point.

- [`TodaysOrderTables`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/blackbox/today/TodaysOrderTables.java) writes both rows in one transaction and never commits it,
  so PostgreSQL rolls it back when the connection closes. JDBC leaves an uncommitted transaction at close to the
  driver, and some databases (Oracle) commit it, which is one more reason to test on the database production uses.
  [`OrderTables`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/blackbox/fixed/OrderTables.java) commits.
- [`OrderTakingTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/blackbox/OrderTakingTest.java) is the "before": unit tests of the order rules, with a stand-in
  warehouse and a list in place of the database. They pass on both versions.
- [`OrderServiceTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/blackbox/OrderServiceTest.java) is the "after": real PostgreSQL
  started by the test, WireMock as the warehouse, the service started from a settings file
  ([`ShopUnderTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/blackbox/ShopUnderTest.java)), an order posted with REST Assured, and the answer, the
  warehouse call (WireMock's `verify`) and the rows written (read with plain JDBC) checked.

## Exercise

`OrderServiceTest` places one order. A shop takes many: the second must get its own id, and both must be kept.

1. Add a test class beside [`OrderServiceTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/blackbox/OrderServiceTest.java) that starts PostgreSQL and the
   service the same way, from a settings file, with WireMock as the warehouse.
2. Post two orders, from customers `C-42` and `C-43`, then check that the warehouse was asked twice (WireMock's
   `verify(2, ...)`) and that the database holds `O-1001` and `O-1002`.
3. Compare with the answer, [`TwoOrdersAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/blackbox/answer/TwoOrdersAnswerTest.java), which runs against
   today's order service with:

```bash
./gradlew :lessons:black-box-tests:test -Pcode=answer   # today's code: 2 of 5 tests fail; the answer finds neither O-1001 nor O-1002 kept
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/black-box-tests.html) (its source is
  [`media/black-box-tests.deck.html`](media/black-box-tests.deck.html)). Arrow keys move between slides, N shows the
  speaker notes, and printing gives one slide per page.

## When to use it

- **First, on an untested application,** before anything inside it changes. Record what it does today, right or
  wrong, then change the code underneath; the tests don't depend on the classes they replace.
- **Start it as it ships:** its own entry point, its own kind of settings, and its own kind of database, started
  for the test. Only the addresses of other teams' services change, to point at stand-ins: never let
  these tests reach another team's real service.
- **Check everything that leaves it:** the answers, the calls it makes, and what it writes (rows, files, messages).
  An answer that looks right can hide a call never made or a row never kept.
- **Inputs:** start with examples the people who run the application know well; better, capture real requests and
  messages and mask their personal data first (see [recorded HTTP responses](../recorded-http-responses/README.md)).
- **Keep a few.** They are slower than unit tests; test the detailed rules in unit tests, and the edges here.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |
| Jackson | 2.x (`com.fasterxml.jackson`) | 2.x (`com.fasterxml.jackson`) |
| REST Assured | 5.5 | 5.5 |
| WireMock | 2.35 (`wiremock-jre8`) | the current version |

AssertJ, the PostgreSQL driver and embedded PostgreSQL (built for Java 8) run on Java 8 as they are.

## Find out more

- WireMock's documentation on [verifying requests](https://wiremock.org/docs/verifying/)
- [REST Assured](https://rest-assured.io), with its user guide
- [Embedded PostgreSQL](https://github.com/zonkyio/embedded-postgres), with how to add it to a build
- [Outside-in HTTP tests](../outside-in-http-tests/README.md), [Checking the requests your code sends](../checking-outgoing-requests/README.md)
  and [Real databases in tests](../real-databases-in-tests/README.md), for each edge on its own
- The toolkit's [characterisation-tests technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/characterisation-tests/technique.yaml)
