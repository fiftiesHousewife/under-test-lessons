# Narration: when an in-memory database is enough

One item per scene of [in-memory-databases.scenes](in-memory-databases.scenes). The intro and closing slides have their
own narration, in [in-memory-databases.slides.md](in-memory-databases.slides.md). Written to be spoken.

1. Step one. Add H2, a SQL database written in Java, to the version catalogue. The whole database is that one library.
2. Step two. H2 goes on the test classpath, and that is all. There is no database server to install, and no container.
   So the tests run on any machine, even the many company laptops where containers can't run.
3. This is the schema, the file that creates the invoices table. The application applies it to production's PostgreSQL.
   The tests apply the very same file, so they never test a table typed in by hand.
4. Here is the code under test, today's invoice book. Each new invoice gets the highest number so far, plus one. With no
   invoices yet, the highest number is null. Null plus one is still null, and Java reads it as 0. So the first invoice
   is number 0.
5. Next, the old way. Every test shares one test database, in a file on disk. The first test to ask for it sets it
   up, and every test after that gets the same one.
6. Its table was typed in by hand, not read from the schema file. So it can drift from the real one, and no test
   would notice.
7. Then it loads 2 invoices, and the table has held them since long ago. Tests add rows, and never take them out.
   So the table is never empty again.
8. This is the weak test. It builds the invoice book on the shared database, and issues 2 invoices.
9. Its checks ask only two things: the first number is greater than 0, and the second follows on. On the shared
   database, the table is never empty, so no test can ask what happens to the very first invoice. [pause 600ms] The
   bug is in the invoice book. The shared table, and a check as loose as more than 0, are why it went unnoticed.
10. Instead, each test gets a fresh database, held in memory. Each one gets its own name, from a counter, so no two
    tests ever share one.
11. H2's documentation gives settings that bring it closer to PostgreSQL, and the database's address adds them. That
    same documentation says these settings cover only a small part of the differences. So they narrow the gap, and
    don't close it.
12. The database keeps one connection open, and applies the real schema, the same file production gets. When it
    closes that connection, the database and its rows are gone. After the first, each new database takes only a few
    milliseconds.
13. JUnit runs the method marked before each, ahead of every test. It starts a fresh database, and builds the invoice
    book on it.
14. After each test, the method marked after each closes the database, and throws it away. No row outlives the test
    that wrote it.
15. So each of the strong tests starts with no invoices at all, and can check exact numbers. The first issues a
    single invoice. It's the shop's first, so it must be number 1.
16. The second issues 3 invoices, one after another. They must be numbered 1, 2 and 3, exactly.
17. One more check keeps the choice honest. Its list names SQL that only PostgreSQL runs, or whose answer depends on
    the database, such as the order of nulls.
18. The test hands it the main code's folder, and it reads every SQL file there, and the text in the Java code. It
    fails on any match, because code like that belongs on a real database. A second test shows the list works: it
    finds both pieces of PostgreSQL's own SQL in a query.
19. We run the tests against today's invoice book. The weak tests, on the shared database, pass, as they always have. On
    a fresh database, the first invoice is number 0, and 3 invoices are numbered 0, 1 and 2. The portable SQL check
    passes, so H2 is the right place for these tests.
20. Now the fix. With no invoices yet, the highest number counts as 0, using a standard SQL function that every
    database runs the same way. We run the same tests. [pause 1s] The first invoice is number 1, and every test passes.
