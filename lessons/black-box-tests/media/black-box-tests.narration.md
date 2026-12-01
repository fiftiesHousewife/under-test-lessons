# Narration: black-box tests of a whole application

One item per scene of [black-box-tests.scenes](black-box-tests.scenes). The intro and closing slides have their own
narration, in [black-box-tests.slides.md](black-box-tests.slides.md). Written to be spoken.

1. Step one. Every library's version lives in the version catalogue, and these are already there. The PostgreSQL
   driver connects to the database. Embedded PostgreSQL starts a real PostgreSQL server for the tests, and a second
   entry picks the PostgreSQL version it brings, 19. REST Assured sends the test's requests. WireMock stands in for the
   warehouse. And Jackson reads and writes the JSON the service sends and receives.
2. Step two, the lesson's own build file. The PostgreSQL driver and Jackson are part of the service, so they ship with
   it. The rest are for the tests only, and never reach production: embedded PostgreSQL, the version it brings, and
   the build of PostgreSQL for Apple silicon Macs. Other machines get theirs by default.
3. Before we test the service from outside, let's see how it starts. Its main method reads a settings file, and starts
   the service from it. [pause 600ms] Starting it connects to the database at the address in the settings, and
   creates the warehouse client with the warehouse's address. [pause 600ms] Then it opens the web server on the port
   the settings give. Those three settings are the edges a black-box test can move.
4. Here is the code under test, the code that saves orders today. It opens a connection to the database. Then it turns
   off automatic commits, so the two inserts form one transaction.
5. Next, it inserts the order and its line. [pause 600ms] And then the method ends, with no commit. When the connection
   closes, the database throws both rows away. Nothing reports an error.
6. These are the unit tests. The fake for the code that saves orders is a plain list, at the top. [pause 600ms] The
   first test builds the order-taking class itself. A stub stands in for the warehouse: a lambda that always says
   there's stock. The list stands in for the database. [pause 600ms] The test checks the order is placed, and that the
   list kept it.
7. The second test gives the warehouse no stock. It checks the order is refused, and the list stays empty. [pause 600ms]
   They pass, because a list keeps whatever it's given. The code with the missing commit never runs.
8. Now the black-box test, starting with WireMock. At the top, the test makes a WireMock server, on any free port, so
   tests never clash over a port. [pause 600ms] Before each test, it starts WireMock, then starts the service. After
   each test, it stops them, so every test starts with a warehouse that has no requests recorded.
9. Next, the database. The test keeps a PostgreSQL server in a field. [pause 600ms] Before each test, it starts a
   fresh one, [pause 300ms] and after the test, it stops it, so every test starts with an empty database.
   [pause 600ms] Starting it takes one line. The library unpacks PostgreSQL from its jar, and starts the real server,
   on a free port. There's no Docker and nothing to install, so it runs on any laptop, and in continuous integration.
10. The test creates no tables itself. The service creates them when it starts, as it does in production. So the test
    also checks that the service's own SQL works on PostgreSQL.
11. Then the settings file. The test writes one just like the file the service ships with. Port zero, so the service
    takes any free port. The database's address, from the library, with its user. And
    WireMock's address, in place of the real warehouse. [pause 600ms] The service reads that file the same way it reads its real
    one. Then the test starts the service through its entry point, exactly as it ships.
12. The test itself knows nothing about the classes inside. First, it tells WireMock to answer as the warehouse would,
    putting the stock aside.
13. Then REST Assured posts an order for 3 pens, as JSON, to the port the service took. It goes in the way a customer's
    order would.
14. Two checks follow. The answer must be a 201, with the order's address and id. And WireMock has recorded every
    request, so the test checks the call the warehouse got: 3 pens to put aside.
15. The third check reads the rows the service wrote. Plain database code connects to the same PostgreSQL, and joins
    the order to its line, one row a line. The order the customer was told about must be there.
16. We run the unit tests and the black-box tests against today's code. The unit tests pass. The refused order passes
    too, because nothing should be written. But the placed order fails. The answer was right, and the warehouse put the
    stock aside. Yet PostgreSQL kept no rows. The order is lost.
17. Now the fixed code, which commits the transaction, so the database keeps both rows. We run the same tests.
    [pause 1s] Every test passes. The answer, the warehouse call and the rows are all what the shop expects.
