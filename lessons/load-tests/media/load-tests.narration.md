# Narration: load tests

One item per scene of [load-tests.scenes](load-tests.scenes). The intro and closing slides have their own narration,
in [load-tests.slides.md](load-tests.slides.md). Written to be spoken.

1. Step one. Add Gatling's Gradle plugin to the version catalogue. The plugin brings Gatling itself, at the same
   version.
2. Step two. Apply the plugin to the lesson. It adds a folder of its own for simulations, beside the tests, and the
   Gatling libraries they need.
3. Step three. A task that runs a simulation. The plugin has one too, but it runs Gatling on the Java that runs
   Gradle. This task uses the lesson's own Java, as the tests do. [pause 600ms] It passes the same switch as the
   tests, so one word chooses today's code or the fix.
4. Step four. Two of Gatling's settings. By default, Gatling warms up with a request to its own website. A test of a
   service on this machine needs no request to the internet, so we turn it off. And we keep only the summary at the
   end of the run on screen.
5. Let's start with the code under test, so we know what each request does. This is today's price service.
   [pause 600ms] Every request reads the whole price list again, from the shop's database. That takes about 20
   milliseconds.
6. It reads the list into one map, shared by every request. Each request empties the map, then fills it again. If two
   requests did that at the same time, the map could end up broken.
7. So that two requests never fill the map at the same time, the whole method is synchronized. [pause 600ms] That
   means requests take turns. One caller waits 20 milliseconds. Thirty callers wait for each other.
8. Next, the ordinary tests the service has now. One asks for a tent, and checks the price. One asks for a product
   the shop doesn't sell.
9. The last one times five prices in a row, and expects them within a second. Each request waits for the one before,
   so no two are ever in the service together. [pause 600ms] The slowness is in the service. Sending one request at
   a time is why these tests never meet it.
10. We run the ordinary tests on today's code. [pause 1s] All three pass. Each request is alone, so it never waits for
    another.
11. And this is the Gatling simulation. It starts the price service, then describes the shoppers. [pause 600ms]
    Each shopper asks for the price of a tent, checks the answer is OK, and pauses for a tenth of a second.
12. The shoppers join over 5 seconds, up to 30 at once, and keep going for 10 seconds more. So the service gets many
    requests at the same moment, as on a busy day.
13. At the top is the agreed limit, as an assertion. The 95th percentile of response times must be under 200
    milliseconds. The simulation's set-up holds the run to it, so a run over the limit fails.
14. We run the simulation on today's price service. [pause 1s] It takes about 20 seconds. Then Gatling prints its
    summary. The 95th percentile is over 600 milliseconds, more than three times the limit. The median is nearly as
    slow, because almost every request queued behind the others. [pause 600ms] Gatling checks the assertion, prints
    false with the real value, and the build stops.
15. Here is the fixed price service. It reads the price list once, when the service starts, into a map that no
    request ever changes.
16. Each request only answers from that map. With nothing shared to change, it needs no lock. [pause 600ms] We run
    the same simulation. [pause 1s] The same 30 shoppers make about six times as many requests, and the 95th
    percentile is a single millisecond. The assertion holds, and the build passes.
