# Narration: database changes with Liquibase

One item per scene of [database-changes-with-liquibase.scenes](database-changes-with-liquibase.scenes). The intro and
closing slides have their own narration, in
[database-changes-with-liquibase.slides.md](database-changes-with-liquibase.slides.md). Written to be spoken.

1. Step one. Add Liquibase to the version catalogue, with embedded PostgreSQL, the PostgreSQL driver, and the H2
   database. Liquibase version five is under the Functional Source License, which becomes the Apache licence after two
   years. Check your company accepts it.
2. Step two. The application applies its own database changes when it starts, so Liquibase is an ordinary
   dependency, at the top. Below it, the tests get H2, an in-memory database, and the PostgreSQL driver. Then embedded
   PostgreSQL, a library that ships the real PostgreSQL server in jars, with one for each operating system.
3. Here is the code under test, today's changelog: the database's history, one change at a time. Each change set has
   an id and an author. This one is add loyalty level, by the shop.
4. Its one change is raw SQL, sent to the database as written. It asks for a column of a very small number type,
   called tiny int. [pause 600ms] Liquibase can't turn raw SQL into each database's own words. So the change works
   only where tiny int exists.
5. This is the first test. It starts H2, the in-memory database the developers use.
6. Then it applies every change to H2, and checks the new column is there. It never tries the database production
   uses.
7. Here is the method that applies the changes, as the application does when it starts. First, Liquibase works out
   which kind of database the connection leads to, so it knows which SQL to write.
8. Then it runs Liquibase's update command, which applies only the changes a database hasn't had yet, and records
   them in a table of its own. So one changelog builds every database: the developers', the test ones, and production.
9. Next comes a second test, on real PostgreSQL, the database production uses. The test starts PostgreSQL itself, on
   a free port, from the jars, with no Docker and no install.
10. It applies the same changes, and checks the same new column. When it ends, the server stops. Nothing skips this
    test. If PostgreSQL can't start, the test fails.
11. We run the tests against today's changelog. H2 takes the change. PostgreSQL refuses it: it has no tiny int type.
    This release would have failed in production, part way through, on production data. And changes are hard to undo
    once they've run.
12. Here is the change written as a Liquibase change: add a column to the customers table. Liquibase writes the right
    SQL for each database. On PostgreSQL, it turns tiny int into small int, the smallest number type PostgreSQL has. We
    run the tests again. [pause 1s] Both databases take every change.
