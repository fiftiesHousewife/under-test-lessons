# Narration: checking the requests your code sends

One item per scene of [checking-outgoing-requests.scenes](checking-outgoing-requests.scenes). The intro and closing
slides have their own narration, in [checking-outgoing-requests.slides.md](checking-outgoing-requests.slides.md).
Written to be spoken.

1. Step one. Add WireMock to the version catalogue. Jackson is there already. The client uses it to write the refund as
   JSON.
2. Step two. Jackson is an ordinary dependency, since the shop's own code uses it. WireMock is a test dependency of the
   lesson.
3. Here is the code under test, today's refund client. First, it builds the refund as JSON: the order, the amount
   and the currency. Look at the amount. It divides the pence by 100, so a refund of 12 pounds 50 goes out as 12.5.
   The provider expects pence.
4. Next, it posts the refund to the provider's refunds address, with the JSON content type. [pause 1s] What's missing
   is a header. The client sets no Idempotency-Key, so a refund sent twice could be paid twice.
5. This is the weak test. A stand-in provider, made with WireMock, answers a post to the refunds address with a 201,
   which means the refund was created, and a refund id.
6. The one check asks whether the client hands that id back. It never looks at what the client sent. So a wrong
   amount, or a missing header, passes.
7. Next, the strong test. At the top, the test makes a WireMock server on a free port, as the stand-in provider. Before
   each test, it starts, and answers the 201 to a post to the refunds address. After each test, it stops.
8. The test sends a refund of 1250 pence. Then it looks in WireMock's request journal for the request the client sent.
   It must be a post to the refunds address, with the shop's key, the JSON content type, and the Idempotency-Key
   header.
9. Its body must equal this JSON, compared field by field, so spacing and the order of the fields don't matter. The
   amount must be 1250, in pence, as the provider expects.
10. A second strong test checks the keys. Here, WireMock's JUnit extension starts and stops the server. The client sends
    two refunds on the same order, then the second one again, as a retry would.
11. The test reads the Idempotency-Key of every request WireMock received. Each refund needs a key of its own. And the
    retry must repeat its key, so the provider pays it only once.
12. We run the tests against today's code. The weak test passes. The strong test fails, and WireMock shows the request
    it expected beside the closest one it got. The Idempotency-Key header is missing, and the amount is 12.5, not 1250.
    The key test fails too: none of the three refunds carried a key. Without these tests, the mistakes would show up
    only at the real provider, when a customer gets the wrong amount back.
13. Here is the fixed client. It puts the amount in the JSON as it is, in pence, with no dividing.
14. And it adds the Idempotency-Key header, made from the refund's own id. A retry sends the same key, and a second
    refund on the same order gets a new one. We run the same tests. [pause 1s] Every test passes. The request is the one
    the provider expects.
