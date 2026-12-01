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
6. These are the tests with WireMock. It starts on a free port, with the recordings kept beside the tests, and replays
   each one: a known postcode, an unknown one, and an outage. The client can't tell the difference, so the tests need
   no network and no account. These are the tests that catch the client's bugs.
7. The second problem is not in the client at all. It's in the test tools, in how we make the recordings. The
   recording test starts 2 WireMock servers on free ports. The first plays the supplier, on this machine. It answers 2
   postcodes, and each answer names a made-up person, with an email address. The second WireMock is the recorder.
8. Now the recording itself. The recorder starts, pointed at the supplier, and keeps the password token each question
   carries. The test asks 2 postcodes through the recorder. Awaitility waits until the recorder has noted both. Then
   the recorder stops, and hands over each recording. The masking step runs on each one, and the test saves it to a
   file.
9. This is the masking test. It reads the saved files back. They must hold no name, no email address and no token.
   And both files must hold the same substitute in place of the name, which proves the answers really named a person.
10. A second test checks the masking step against a recording that holds every kind of password and key, in the
    question and in the answer. Once masked, none of them may be left.
11. We run the tests against today's code, and two separate faults show up. [pause 1s] First, the client. The real
    service test is skipped, and the replay tests catch two bugs. An unknown postcode gives an empty town instead of
    none. And an outage gives a confusing error about JSON. [pause 1s] Second, the test tools. Today's masking step
    masks nothing. So the masking test finds the name, the email address and the token in the saved files, and the
    credentials test finds every kind of password and key.
12. The first fix is in the client. It checks what the supplier said before it reads a town. An unknown postcode gives
    no town, and an outage says the supplier is unavailable.
13. The second fix is in the test tools: the masking step. It drops the token, and any cookie or key, and swaps each
    name and email address for a keyed substitute. Next comes the substitute itself: a short code from the value and a
    secret test key, with HMAC, a standard method that comes with Java. The same value always gives the same
    substitute, so repeated names still match. Without the key, there's no way back to the person. We run the same
    tests. [pause 1s] Every recorded answer is handled, and the saved recordings hold no personal data.
