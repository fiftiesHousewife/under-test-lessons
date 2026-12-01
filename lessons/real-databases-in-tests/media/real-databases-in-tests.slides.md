# Slides: real databases in tests

Sources: postgresql.org documentation, ORDER BY (nulls sort as if larger than any value, so last in ascending order,
unless NULLS FIRST is given); h2database.com, features, compatibility (H2 sorts nulls first by default; its modes, such
as MODE=Oracle and MODE=MSSQLServer, emulate some behaviour of other databases, and "only a small subset of the
differences between databases are implemented in this way"); github.com/zonkyio/embedded-postgres (Apache 2.0 licence;
a fork of OpenTable's embedded PostgreSQL, made in 2018; runs real PostgreSQL from binaries shipped in jars on Maven
Central, for macOS, Windows and Linux, with no Docker; its binaries BOM sets the PostgreSQL version, here 19);
docs.oracle.com, Oracle Database Licensing Information User Manual and Installation Guide (Oracle Database Free, named
Oracle AI Database Free in the latest release, is released under the Oracle Free Use Terms and Conditions, which allow
developing, testing, prototyping and demonstrating applications; limited to 2 CPUs, 2 GB of memory and 12 GB of user
data); learn.microsoft.com, Editions and supported features of SQL Server 2022 (Developer edition "is licensed for use
as a development and test system, not as a production server"), and microsoft.com's SQL Server downloads ("the free
Developer edition for non-production development and testing"); testcontainers.com (starts real software, such as a
database, in a throwaway container).

## intro: Real databases in tests
- The problem: a customer with no orders is called last
- The fix: test on the real database
- The tool: embedded PostgreSQL
Picture: road
Say: Let's look at using real databases in tests. Embedded PostgreSQL is a library that starts a real PostgreSQL
  server inside a test. We'll see a query that passes on an in-memory database, and goes wrong on the real one. A test
  on real PostgreSQL catches it. Then we look at what to do when production runs another database. [pause 1s]

## intro: Our example: who to call first
- Customers, and the date of their last order
- Sales first calls those who have never ordered, then those who ordered longest ago
- The calling order comes from a SQL query
Picture: statement
Say: Our example keeps customers, and the date of their last order. The sales team first calls those who have never
  ordered, then those who ordered longest ago. And the calling order comes from a SQL query.

## intro: The test on H2
- H2 stands in for the real database
- Quick, with nothing to install
- It sorts customers who never ordered first
Diagram: The in-memory test
Say: The first test runs the query on H2, a database held in memory. H2 stands in for the real database. It's quick,
  and needs nothing installed. The query never says where a missing date goes, so the database decides. H2 puts
  customers who never ordered first, and the test passes. But the real database is outside the test's frame.

## intro: The test on real PostgreSQL
- The same query, on the database production uses
- PostgreSQL sorts a missing date last
- Now the database is inside the frame
Diagram: The real-database test
Say: The second test runs the same query on real PostgreSQL, the database production uses. PostgreSQL sorts a missing
  date after every real one, so the customers who never ordered come last. Now the database is inside the test's
  frame, and the difference fails the test.

## intro: Real PostgreSQL, started by the test
- A library ships the PostgreSQL server in jars
- Each test starts its own, on a free port
- No Docker and no install
- If PostgreSQL can't start, the test fails
Picture: database
Say: To run the real database, the test uses a library called embedded PostgreSQL. It packs the PostgreSQL server
  itself into ordinary jars, for Mac, Linux and Windows. Each test starts its own server on a free port, and stops it
  afterwards. It needs no Docker and no install. And if PostgreSQL can't start, the test fails. It never quietly
  skips. [pause 600ms] Where your company allows containers, a library called Testcontainers does the same job in a
  container.

## intro: When production isn't PostgreSQL
- Older code often runs on Oracle, SQL Server or DB2
- Each has its own SQL, sorting, dates and locking
- And its own built-in functions
- No library starts them inside a test
Picture: server
Say: So far, production runs PostgreSQL. Often, it doesn't. Older code often runs on Oracle, SQL Server or DB2. Each
  speaks its own version of SQL, called a dialect. Each sorts, stores dates, locks rows and names its built-in
  functions in its own way. And their servers belong to their makers. No library starts them inside a test, as
  embedded PostgreSQL does.

## intro: What PostgreSQL can stand in for
- Standard SQL, transactions and constraints
- Much of what an in-memory database gets wrong
- Not one vendor's own SQL
- Not how that vendor's database behaves
Picture: scales
Say: So how far can embedded PostgreSQL stand in for them? [pause 1600ms] It's good for standard SQL, transactions and
  constraints. And it catches much of what an in-memory database gets wrong. But it can't stand in for one vendor's
  own SQL, or for how that vendor's database behaves. A query written for Oracle may not even run on PostgreSQL.

## intro: H2's compatibility modes
- H2 can accept much of Oracle's or SQL Server's SQL
- It still doesn't behave like either database
- Good for catching typos
- Not for proving the SQL works
Picture: switch
Say: And what about H2? [pause 1600ms] H2 has compatibility modes, with one for Oracle and one for SQL Server
  among them. In a mode, H2 accepts much of that database's SQL. But its own documentation says it copies only a small
  part of the differences between databases. So a compatibility mode is good for catching typos. It can't prove the
  SQL works on the real database.

## intro: Your own copy of the real database
- A container, where the company allows it
- Installed on your PC, from a free developer edition
- Oracle Database Free, or SQL Server Developer edition
- Inside a company, IT packages it for you
Picture: plug
Say: When code depends on one vendor's database, test it on that database. There are four routes, each with its cost.
  The first two give each developer a copy of their own. [pause 600ms] The first is a container, where the company
  allows containers. [pause 600ms] The second is the database installed on your PC. Oracle and Microsoft both have free
  editions for development and testing: Oracle Database Free, and SQL Server Developer edition. Inside a company, you
  usually can't download them from the internet. But IT can package them securely for installation, like any approved
  software. The cost is a large install on every laptop.

## intro: A real database you share
- A shared test database, with tables for each developer or run
- Or the real database only in continuous integration
- Shared means slower answers, and data left behind
Picture: layers
Say: The other two routes share one real database. [pause 600ms] The third is a shared test database, which the
  company provides. Each developer, or each run in continuous integration, gets its own schema: its own private set of
  tables. The cost is a database that must be reachable, and data that tests leave behind. [pause 600ms] The fourth runs
  the tests on the real database only in continuous integration. It's the cheapest to set up. But you hear about a
  problem only after you push.

## intro: When to use which
- How fast the tests run
- How true their result is
- What they cost to set up
- What the company allows
Picture: map
Say: So when do you use which? [pause 1600ms] Weigh four things. How fast the tests run. [pause 300ms] How true their
  result is. [pause 300ms] What they cost to set up. [pause 300ms] And what the company allows. An in-memory database
  is the fastest, and the least true. The vendor's own database is the truest, and the hardest to reach.

## intro: A clear default
- Most database tests: embedded PostgreSQL
- Code that uses only plain SQL: an in-memory database will do
- Queries in one vendor's dialect: that vendor's database
- By whichever route the company allows
Picture: checklist
Say: Here's a clear default. Run most database tests on embedded PostgreSQL. Where the code uses only plain SQL, an
  in-memory database will do. Then test the few queries that depend on one vendor's dialect on that vendor's database,
  by whichever route your company allows.

## intro: Keep the vendor tests apart
- Mark them with a tag, or give them their own source set
- Run them where the real database exists
- If it's missing there, they fail
- They never quietly skip
Picture: tag
Say: Keep those few tests apart from the rest. Mark them with a JUnit tag, or give them a source set of their own.
  Elsewhere, the build leaves them out. Run them wherever the real database exists, such as continuous integration.
  And if the database is missing there, the tests fail, loudly. A test that quietly skips hides the problem. The build
  looks green, and no test ran.

Include: how-we-build

## closing: When to use a real database
- In discovery: find the queries that depend on the database
- Every query, stored procedure and schema change production depends on
- Quick fakes for logic that doesn't touch the database
- Every pull request runs the PostgreSQL tests
Picture: map
Say: When should you test on a real database? [pause 1600ms] Start in discovery, by finding the queries that depend
  on the database. Then test every query, stored procedure and schema change that production depends on. Keep quick
  tests, with fakes, for logic that doesn't touch the database. And because embedded PostgreSQL needs nothing
  installed, every pull request can run the PostgreSQL tests.

## closing: Where embedded PostgreSQL came from
- A fork of OpenTable's embedded PostgreSQL, made in 2018
- Free, under the Apache licence
- Real PostgreSQL servers, packed in jars for each system
Picture: book
Say: Embedded PostgreSQL began in 2018, as a fork of a library from a company called OpenTable.
  OpenTable's version now runs PostgreSQL in Docker. This fork kept running the real server straight from jars. It's
  free, under the Apache licence, with a jar of PostgreSQL for each operating system.

## closing: Find out more
- https://github.com/zonkyio/embedded-postgres — embedded PostgreSQL, with how to add it to a build
- https://www.h2database.com/html/features.html#compatibility — H2's compatibility modes, and their limits
- https://testcontainers.com — Testcontainers, where containers are allowed
- {lessons-repo}/tree/main/lessons/real-databases-in-tests — run this lesson yourself: its test code and examples
- Exercise: tell H2 to sort nulls as PostgreSQL does; the README has the steps and the answer
Picture: globe
Say: To find out more, start with embedded PostgreSQL's guide to adding it to a build, and H2's page on its
  compatibility modes. The links on screen also take you to Testcontainers, and to this lesson's test code and
  examples, to run yourself. And try the exercise in the README: tell H2 to sort nulls as PostgreSQL does, and watch
  today's query fail on H2 too.
