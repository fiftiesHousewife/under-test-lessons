# Narration: slow and failing dependencies

One item per scene of [slow-and-failing-dependencies.scenes](slow-and-failing-dependencies.scenes). The intro and
closing slides have their own narration, in
[slow-and-failing-dependencies.slides.md](slow-and-failing-dependencies.slides.md). Written to be spoken.

1. Step one. Add WireMock to the version catalogue. Jackson is there already. The client uses it to read the
   supplier's JSON.
2. Step two. Jackson is an ordinary dependency, since the shop's own code uses it. WireMock is a test dependency of the
   lesson.
3. Here is the code under test, today's stock client. It builds a request for an item's stock, sends it, and reads the
   number from the answer. [pause 1s] Look at what the request lacks. It has no timeout, no limit on how long to wait.
   So Java's HTTP client will wait for ever.
4. Below, the client handles a failed connection. It wraps the error, and throws it on. Nothing turns it into an answer
   the shop can use, so the customer sees an error page.
5. Every test starts the same way. It makes a WireMock server on a free port, as the stand-in supplier. Before each
   test, the server starts. After each test, it stops.
6. Next, the weak tests. In the first, the stand-in supplier answers at once, with 12 kettles in stock. The shop must
   say 12 in stock.
7. In the second, it answers at once with an outage: 503, which means the service is unavailable. The shop handles
   that too. [pause 1s] But neither test tries a supplier that is slow, or one that drops the connection. So the
   missing timeout never shows. Real services do both, most often when they are busy.
8. Now, the strong tests. The first makes the supplier answer 5 seconds late, with a fixed delay. Otherwise, it's the
   same answer as before.
9. The test allows the shop 3 seconds, and stops it there if it's still waiting. So a shop with no timeout can't hang
   the build. Within that time, the shop must say the supplier is unavailable, because no answer came
   within half a second.
10. The second strong test sends the whole answer, but slowly. WireMock says OK at once, then sends the rest a few
    letters at a time, over 5 seconds. Within the same 3 seconds, the shop must say the supplier is unavailable,
    because the whole answer didn't arrive within a second.
11. The third strong test runs 3 times, once for each fault: a connection reeset, [pause 400ms] an empty response,
    [pause 400ms] and an OK status followed by garbage.
12. Each time, WireMock breaks the connection with that fault. And every time, within the same 3 seconds, the shop
    must say, supplier unavailable, because the connection failed.
13. We run the tests against today's code. The weak tests pass. The 5 strong tests fail. The slow supplier, and the
    answer that trickled in, kept the shop waiting past its 3 seconds. And each broken connection came back as an
    exception, not as a clear answer. In the shop, one slow supplier would hold up every page that calls it.
14. Now the fixed client. Its HTTP client gets a connect timeout, a limit on how long to wait for the supplier to pick
    up. Here, the tests give it half a second.
15. Each request gets a response timeout as well, a limit on how long to wait for the answer to start. That's half a
    second too.
16. But Java stops counting that limit once the answer starts. An answer that trickles in could still take for ever. So
    the client sends the request, then waits for the whole answer for both limits together, one second here. If the
    answer isn't all in by then, the client gives up on it.
17. Last, the fallbacks. A limit that runs out becomes supplier unavailable, saying which limit it was, and how long.
    Any other failed connection, or an answer it can't read, becomes supplier unavailable too, with the reason. We run
    the same tests. [pause 1s] Every test passes, and none of them waits much more than a second.
