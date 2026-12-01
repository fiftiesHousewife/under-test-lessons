# Narration: outside-in HTTP tests

One item per scene of [outside-in-http-tests.scenes](outside-in-http-tests.scenes). The intro and closing slides have
their own narration, in [outside-in-http-tests.slides.md](outside-in-http-tests.slides.md). Written to be spoken.

1. Step one. Add REST Assured, a test library, to the version catalogue. Only the tests use it. Jackson is there
   already. The service uses it to read and write JSON.
2. Step two. Jackson is an ordinary dependency, since the service's own code uses it. REST Assured is a test
   dependency of the lesson.
3. Here is the code under test, today's booking service. It works out the price, or refuses the booking. Either way,
   it answers with a 200, and puts any error in the body. So a caller may think the room is booked.
4. These are tests from inside. They call the service's classes directly, and check the price and the
   refusal. They never check what a caller gets back.
5. Now, tests from outside, called outside-in tests. Each test starts the service, and stops it afterwards. They go
   through its API only, the interface it offers other systems.
6. REST Assured sends real web requests to the service, as a caller would, and a test reads like a sentence. Given a
   request for room 101, for 2 nights. When we post it to the bookings address. Then the status code, the address of
   the new booking, and the price must be right. The second test expects a booking for no nights to be refused, with
   a 400 and the reason. Knowing nothing of the classes inside, these tests keep working while we rewrite an old
   service underneath them.
7. We run the tests against today's service. The inside tests pass. The outside tests fail, and say exactly what came
   back. A refused booking comes back as a 200, where the test expected a 400. And a new booking has no address.
8. Now the service that answers with a 201 or a 400. We run the same tests. [pause 1s] Every test passes.
