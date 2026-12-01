# Slides: when an in-memory database is enough

Sources: h2database.com features page (in-memory databases: jdbc:h2:mem: with a name, kept while a connection is open,
or for the life of the program with DB_CLOSE_DELAY=-1; compatibility modes, with
MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH given for PostgreSQL, and "only a small subset of
the differences between databases are implemented in this way"); h2database.com history page (development started in
May 2004, first published in December 2005, by the author of Hypersonic SQL; H2 stands for Hypersonic 2 and shares no
code with it); h2database.com licence page (MPL 2.0 or EPL 1.0); this repository's decision that every lesson works
inside a company (many company laptops, Windows ones especially, can't run containers).

## intro: When an in-memory database is enough
- The shop's first invoice is number 0
- Every test passes
- The tests share one old database
Picture: road
Say: This lesson covers in-memory databases: when one is enough for a test, and when it isn't. H2 is a database that
  runs inside the test, in memory. [pause 600ms] Here is what it catches. The shop's very first invoice gets number 0.
  And every test passes, because the tests share one old database that is never empty.

## intro: Our example: a shop's invoice numbers
- Every invoice the shop sends gets its own number
- Each new number is one more than the highest so far
- The shop's very first invoice should be number 1
Picture: statement
Say: Our example is a shop's invoices. Every invoice it sends gets its own number. Each new number is one more than the
  highest so far. And the shop's very first invoice should be number 1.

## intro: Why no test finds invoice 0
- With no invoices, the highest number is null
- Null plus one is still null, and Java reads it as 0
- The shared test database has held 2 invoices for years
- So no test ever starts from an empty table
Picture: magnifier
Say: So why does no test find invoice 0? [pause 1600ms] With no invoices yet, the highest number is null. Null plus one
  is still null, and Java reads it as 0. But the tests all share one test database, on disk. It has held 2 invoices for
  years, and the tests add more. So no test ever starts from an empty table.

## intro: H2
- A SQL database written in Java
- One library on the test classpath, nothing to install
- It can keep a whole database in memory
- A fresh one takes a few milliseconds
Picture: database
Say: H2 is a SQL database written in Java. It's one library on the test classpath, so there's no server to install, and
  no container. It can keep a whole database in memory, gone when its last connection closes. So each test can have a
  fresh, empty database of its own, in a few milliseconds.

## intro: What the shared-database test covers
- The invoice book and its SQL, inside the frame
- A shared database on disk, typed in by hand
- It is never empty
Diagram: The shared-database test
Say: Here are today's tests. The invoice book and its SQL are inside the frame, on a database. But the database is one
  file on disk, shared by every test. Its table was typed in by hand, and its rows are never cleared. So the bug is in
  the frame, yet no test can reach the empty table that shows it.

## intro: What the fresh-database test covers
- The same invoice book and SQL
- A fresh H2 database for each test, in memory
- The real schema, the file production uses
Diagram: The fresh-database test
Say: And the strong tests. The same invoice book and SQL are inside the frame. Each test gets a fresh H2 database, in
  memory, with the real schema, the file production uses. It starts empty, so the test can check the very first
  invoice, and invoice 0 shows.

Include: how-we-build

## closing: When an in-memory database is enough
- For the code's own logic, in plain SQL that every database runs the same way
- A fresh database for each test, or each test class, with the real schema
- Keep it honest: a check for vendor-only SQL, or the same tests tagged to run on both databases
Picture: map
Say: When is an in-memory database enough? [pause 1600ms] When the test is about the code's own logic, in plain SQL that
  every database runs the same way. Give each test, or each test class, a fresh database with the real schema. And keep
  the choice honest, with a check for vendor-only SQL, or the same tests, tagged to run on both databases.

## closing: When you need the real database
- When the test is about the database's own behaviour
- The order of nulls, dates and time zones, comparing text, locking
- SQL that only one database runs, stored procedures, and schema changes
- lesson: Real databases in tests (real-databases-in-tests)
Picture: server
Say: When do you need the real database? [pause 1600ms] When the test is about the database's own behaviour. The order
  it sorts nulls in, dates and time zones, how it compares text, and locking. And SQL that only one database runs,
  stored procedures, and changes to the schema. For those, the next step is the lesson on real databases in tests.

## closing: Where H2 came from
- Started in 2004, and first published in 2005
- By the author of Hypersonic SQL: H2 stands for Hypersonic 2, built from scratch
- Free under the Mozilla Public License 2.0 or the Eclipse Public License 1.0
Picture: book
Say: H2 was started in 2004, and first published in 2005, by the author of an earlier Java database, Hypersonic SQL. The
  name stands for Hypersonic 2, but it's a fresh start, written from scratch. It's free, under the Mozilla or Eclipse
  public licences.

## closing: Find out more
- https://h2database.com/html/features.html — H2's features: in-memory databases and compatibility modes
- https://h2database.com — H2's home page
- {lessons-repo}/tree/main/lessons/in-memory-databases — run this lesson yourself: its test code and examples
- Exercise: check that a fresh database refuses an invoice with no customer; the README has the steps and the answer
Picture: globe
Say: To find out more, start with H2's features page, which explains in-memory databases and compatibility modes. The
  links on screen also take you to this lesson's test code and examples, to run yourself. And try the exercise in the
  README: check that a fresh database, with the real schema, refuses an invoice with no customer.
