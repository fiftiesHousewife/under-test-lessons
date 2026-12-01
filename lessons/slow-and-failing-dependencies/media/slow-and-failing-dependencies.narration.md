# Narration: slow and failing dependencies

One item per scene of [slow-and-failing-dependencies.scenes](slow-and-failing-dependencies.scenes). The intro and
closing slides have their own narration, in
[slow-and-failing-dependencies.slides.md](slow-and-failing-dependencies.slides.md). Written to be spoken.

1. Step one. Add WireMock to the version catalogue. Jackson is there already. The client uses it to read the
   supplier's JSON.
2. Step two. Jackson is an ordinary dependency, since the shop's own code uses it. WireMock is a test dependency of the
   lesson.
3. Here is the code under test, today's stock client. It asks the supplier for an item's stock, and reads the number
   from the answer. Look at the request. It has no timeout, no limit on how long to wait, so Java's HTTP client will
   wait for ever. And when the connection fails, the client passes the error on, so the customer sees an error page.
4. Every test starts the same way. It makes a WireMock server on a free port, as the stand-in supplier. Before each
   test, the server starts. After each test, it stops.
5. This is the weak test. The stand-in supplier answers at once. Once with 12 kettles in stock, and once with an
   outage: 503, which means the service is unavailable. The shop handles both. But nothing tries a supplier that is
   slow, or one that drops the connection. Real services do both, most often when they are busy.
6. Now, the strong tests. The first makes the supplier answer 5 seconds late, with a fixed delay. The test allows the
   shop 3 seconds, and stops it there if it's still waiting, so a shop with no timeout can't hang the build.
7. Next, WireMock breaks the connection. The second test runs 3 times, once for each fault: a connection
   reeset, [pause 400ms] an empty response, [pause 400ms] and an OK status followed by garbage.
   Every time, the shop must say, supplier unavailable.
8. We run the tests against today's code. The weak tests pass. The 4 strong tests fail. The slow supplier kept the shop
   waiting past its 3 seconds. And each broken connection came back as an exception, not as a clear answer. In the
   shop, one slow supplier would hold up every page that calls it.
9. Now the fixed client. Its HTTP client gets a connect timeout, and each request gets a read timeout, here half a
   second. A timeout, or any failed connection, becomes supplier unavailable, with the reason. We run the same tests.
   [pause 1s] Every test passes, and none of them waits more than a second.
