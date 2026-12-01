# Narration: real databases in tests

One item per scene of [real-databases-in-tests.scenes](real-databases-in-tests.scenes). The intro and closing slides
have their own narration, in [real-databases-in-tests.slides.md](real-databases-in-tests.slides.md). Written to be
spoken.

1. Step one. Add embedded PostgreSQL, the PostgreSQL driver, and the H2 database, to the version catalogue. A second
   entry sets which PostgreSQL the library starts, here version 19.
2. Step two. The tests get H2, the PostgreSQL driver, and embedded PostgreSQL. The server comes in a jar for each
   operating system. Apple silicon Macs need one more line. Every other machine gets its own by default.
3. Here is the code under test, today's query. It sorts by the date of the last order, oldest first. It never says
   where a missing date goes. The comment above it warns that databases differ on that.
4. This is a test on H2, a database held in memory. It's quick, and needs nothing installed. The first lines make
   a new H2 database for the test, and build the code under test on it. But H2 isn't the database production uses.
5. Both tests start from the same 3 customers. Ada has the most recent order. Bob has never ordered, so he has no
   date at all. Cy's last order is older than Ada's.
6. Back in the H2 test, the check. Bob has never ordered, so the test expects Bob first, then Cy, then Ada. That's
   the order the sales team should call them in.
7. Now, the same test on real PostgreSQL, the database production uses. Its first line starts PostgreSQL itself, on
   a free port, from the jars. When the test ends, it stops the server. Nothing skips it. If PostgreSQL can't start,
   the test fails.
8. Inside, it takes a connection to the database, and adds the same 3 customers. Then it expects the same order:
   Bob, then Cy, then Ada. Only the database differs.
9. We run the tests against today's query. On H2, it passes. On PostgreSQL, it fails. H2 puts customers who never
   ordered first. PostgreSQL sorts a missing date after every real one, so Bob comes last. The sales team would never
   call him.
10. Next, the query that says where customers who never ordered belong: nulls first. We run the tests again.
    [pause 1s] Both databases agree.
