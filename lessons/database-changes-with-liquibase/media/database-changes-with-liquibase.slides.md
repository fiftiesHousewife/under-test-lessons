# Slides: database changes with Liquibase

Sources: liquibase.org and github.com/liquibase/liquibase (changelogs and changesets; Liquibase 5 published under
FSL-1.1-ALv2, which becomes Apache 2.0 after two years, per the licence in its Maven Central POM); postgresql.org
data types (no TINYINT; SMALLINT is the smallest integer type); github.com/zonkyio/embedded-postgres (Apache 2.0
licence; runs real PostgreSQL from binaries shipped in jars, for macOS, Windows and Linux, with no Docker).

## intro: Database changes with Liquibase
- A change adds a column to the customers table
- It works on the developers' in-memory database
- It fails in production
Picture: road
Say: The next stop on the journey is testing database changes on the real database, inside a test. We'll use two
  libraries, Liquibase and embedded PostgreSQL. [pause 600ms] Here is the problem. A change adds a column to the shop's
  customers table. It works on the developers' in-memory database. And it fails in production.

## intro: Our example: a loyalty level
- Customers are stored in a customers table
- A new change adds a loyalty level to each customer
- The change was tried only on the developers' in-memory database
Picture: statement
Say: Our example stores customers in a customers table. A new change adds a loyalty level to each customer. And that
  change was only ever tried on the developers' in-memory database.

## intro: Liquibase
- A tool that applies database changes in order
- A file called a changelog lists each change
- It records which changes a database has had
- The application runs it when it starts
Picture: changelog
Say: Liquibase is a tool that applies changes to a database, in order. A file called a changelog lists each change.
  It is the database's history. Liquibase records which changes a database has had, in a table of its own, and
  applies only the new ones. Our application runs it when it starts.

## intro: Why the change fails in production
- A developer wrote it as raw SQL
- It asks for a TINYINT column
- H2 has that type, and PostgreSQL doesn't
- The tests only ever use H2
Picture: magnifier
Say: So why does the change fail in production? [pause 1600ms] A developer wrote it as raw SQL, which goes to the
  database as it is. It asks for a column of a very small number type, called tiny int. H2, the in-memory database,
  has that type. PostgreSQL, the database production uses, doesn't. And the tests only ever apply the changes to H2.

## intro: What the test on H2 covers
- Liquibase and the changelog, inside the frame
- H2 stands in for the real database
- It takes the raw SQL as written
Diagram: The test on H2
Say: Here's the test on H2. The code that applies the changes, Liquibase, and the changelog are inside the frame. H2, a
  database held in memory, stands in for the real one. It's quick, and needs nothing installed. But it takes the tiny
  int column, so the test passes. The real database never takes part.

## intro: Real PostgreSQL, started by the test
- A library ships the PostgreSQL server in jars
- Each test starts its own, on a free port
- If PostgreSQL can't start, the test fails
- lesson: Real databases in tests (real-databases-in-tests)
Picture: database
Say: Embedded PostgreSQL is a library that packs the PostgreSQL server itself into ordinary jars, one for each operating
  system. Each test starts its own server on a free port, and stops it afterwards. It needs no Docker and no install.
  And if PostgreSQL can't start, the test fails. It never quietly skips. The lesson on real databases in tests shows
  it in more depth.

## intro: What the test on PostgreSQL covers
- The same changes, applied by the same code
- Real PostgreSQL, started by the test
- Now the real database is inside the frame
Diagram: The test on PostgreSQL
Say: Now the test on PostgreSQL. It applies the same changes, with the same code. This time the database production
  uses is inside the frame, started by the test. So PostgreSQL's refusal fails the test, before the change ships.

Include: how-we-build

## closing: When to test database changes
- Every change, every time: apply the whole changelog to a fresh real database in the build
- Prefer Liquibase changes to raw SQL
- When raw SQL is needed, test it on every database you run
- Check the licence: Liquibase 5 uses the Functional Source License
- Flyway is an alternative
Picture: map
Say: When should you test database changes? [pause 1600ms] Every change, every time: apply the whole changelog to a
  fresh, real database in the build. Prefer Liquibase changes to raw SQL, and when you need raw SQL, test it on every
  database you run. And check the licence: Liquibase five uses the Functional Source License, so confirm your company
  accepts it. Flyway is another choice, with the same idea. And where your company allows containers, a library called
  Testcontainers can start the database in a container instead.

## closing: Where Liquibase came from
- An open-source tool for database changes, first released in 2006
- Changelogs can be written in YAML, XML, JSON or SQL
- Embedded PostgreSQL gives each test a fresh, real database to apply them to
Picture: book
Say: Liquibase is an open source tool for database changes, first released in 2006. Changelogs can be written in YAML,
  XML, JSON, or plain SQL. And embedded PostgreSQL gives each test a fresh, real database to apply them to.

## closing: Find out more
- https://docs.liquibase.com — Liquibase documentation
- https://github.com/zonkyio/embedded-postgres — embedded PostgreSQL, with how to add it to a build
- {lessons-repo}/tree/main/lessons/database-changes-with-liquibase — run this lesson yourself: its test code and examples
- Exercise: check the SQL Liquibase would send PostgreSQL, with no database at all; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the Liquibase documentation, and embedded PostgreSQL's guide to adding it to a
  build. The links on screen also take you to this lesson's test code and examples, to run yourself. And try the
  exercise in the README: have Liquibase write out the SQL it would send PostgreSQL, with no database at all, and check the type it gives the column.
