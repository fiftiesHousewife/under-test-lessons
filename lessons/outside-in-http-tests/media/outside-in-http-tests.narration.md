# Narration: outside-in HTTP tests

One item per scene of [outside-in-http-tests.scenes](outside-in-http-tests.scenes). The intro and closing slides have
their own narration, in [outside-in-http-tests.slides.md](outside-in-http-tests.slides.md). Written to be spoken.

1. Step one. Add REST Assured, a test library, to the version catalogue. Only the tests use it. Jackson is there
   already. The service uses it to read and write JSON.
2. Step two. Jackson is an ordinary dependency, since the service's own code uses it. REST Assured is a test
   dependency of the lesson.
3. Here is the code under test, today's booking service. It reads the number of nights from the request. Then it
   works out the price, and answers with a 200, the nights and the price. Look at what's missing: no address for the
   new booking.
4. A booking refused for too few nights gets the same treatment: the service still answers with a 200. The error
   is only in the body. So a caller that checks the status code may think the room is booked.
5. These are tests from inside. They call the service's classes directly. The first check asks the class that prices
   bookings for 2 nights, and expects 180 pounds, written in pence.
6. Its other check asks it for no nights, and expects it to refuse, with the reason. Both pass. But neither sends a
   request, so they never check what a caller gets back.
7. Now, tests from outside, called outside-in tests. Each test starts the service, and stops it afterwards. They go
   through its API only, the interface it offers other systems.
8. REST Assured sends real web requests to the service, as a caller would, and a test reads like a sentence. Given a
   request for room 101, for 2 nights. When we post it to the bookings address.
9. Then come the checks on what the caller gets back. The status code must be 201. The answer must carry the new
   booking's address. And the price must be 180 pounds.
10. The second test asks for a booking of no nights. It expects a 400, and the reason in the body. Knowing nothing of
    the classes inside, these tests keep working while we rewrite an old service underneath them.
11. We run the tests against today's service. The inside tests pass. The outside tests fail, and say exactly what came
    back. A refused booking comes back as a 200, where the test expected a 400. And a new booking has no address.
12. Next, the service that answers with a 201 or a 400. Its first check is new. A request with no nights at all gets a
    400, and says that nights is required.
13. When the price works out, the service sets the new booking's address, and answers with a 201, which a caller can
    trust.
14. And a booking refused for too few nights now gets a 400, with the reason. We run the same tests. [pause 1s] Every
    test passes.
