# Narration: recorded HTTP responses

One item per scene of [recorded-http-responses.scenes](recorded-http-responses.scenes). The intro and closing slides
have their own narration, in [recorded-http-responses.slides.md](recorded-http-responses.slides.md). Written to be
spoken.

1. Step one. Add WireMock to the version catalogue. Add Awaitility too. It's a small library that waits until
   something has happened, and the recording test needs it.
2. Step two. Add both as test dependencies of the lesson.
3. Here is the code under test, today's postcode client. It asks the supplier's web service for a postcode, and reads
   the town from every answer, whatever the supplier said.
4. This is a test against the supplier's real service. It runs only where the network and an account are
   available, so almost everywhere, it skips. That's why the client's bugs never showed up.
5. This is a recorded answer, a small file. It pairs the request with what the supplier sent back. This one is an
   outage. The supplier responds with 503, which means the service is unavailable, and sends a web page instead of
   JSON. We write the rare answers like this one by hand.
6. The other recordings come from the recording test. It starts 2 WireMock servers on free ports. The first plays the
   supplier, on this machine. It answers 2 postcodes, and each answer names a made-up person, with an email address.
   The second WireMock is the recorder.
7. Now the recording itself. The recorder starts, pointed at the supplier, and keeps the password token each question
   carries. The test asks 2 postcodes through the recorder. Awaitility waits until the recorder has noted both. Then
   the recorder stops, and hands over each recording. The masking step runs on each one, and the test saves it to a
   file.
8. Recordings copy real answers, so they can hold personal data. The first test saves them unchanged, and finds a
   person's name, email address and token in the files. The second masks them first. It expects none of these, and
   one substitute for the name, in both files.
9. Now, the tests with WireMock. It starts on a free port, with the recordings kept beside the tests, and replays each
   one: a known postcode, an unknown one, and an outage. The client can't tell the difference, so the tests need no
   network and no account.
10. We run the tests against today's code. The real service test is skipped. The recordings show two bugs in the
    client. An unknown postcode gives an empty town instead of none. And an outage gives a confusing error about JSON.
    The saved recordings still hold the name, the email address and the token. And today's masking step leaves
    every kind of password and key in place.
11. Here is the masking step. It drops the token, and any cookie or key, and swaps each name and email address for a
    keyed substitute. Next comes the substitute itself: a short code from the value and a secret test key, with
    HMAC, a standard method that comes with Java. The same value always gives the same substitute, so repeated names
    still match. Without the key, there's no way back to the person. The lesson on masking captured data explains
    keyed substitutes in full.
12. Now the fixed code: the client that checks what the supplier said first, and the masking step. We run the same
    tests. [pause 1s] Every recorded answer is handled, and the saved recordings hold no personal data.
