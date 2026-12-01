# Narration: recorded HTTP responses

One item per scene of [recorded-http-responses.scenes](recorded-http-responses.scenes). The intro and closing slides
have their own narration, in [recorded-http-responses.slides.md](recorded-http-responses.slides.md). Written to be
spoken.

1. Step one. Add WireMock to the version catalogue. Add Awaitility too. It's a small library that waits until something
   has happened, and the recording test needs it.
2. Step two. Add both as test dependencies of the lesson.
3. Here is the code under test, today's postcode client. It asks the supplier's web service for a postcode, and reads
   the town from the body of every answer. [pause 1s] What's missing is a look at what the supplier said. An unknown
   postcode, or an outage, gets read as if it held a town.
4. This is a test against the supplier's real service. The highlighted line lets it run only where an address for the
   real service is set, with an account. So almost everywhere, it skips.
5. When it does run, it asks for a known postcode, and expects Leeds. That's the happy answer, the one the real service
   gives on demand. An unknown postcode or an outage are rare, so no test ever met them. That's why the client's bugs
   never showed up.
6. A recorded answer is a small file. It pairs the request with what the supplier sent back. This one is an outage. The
   supplier responds with 503, which means the service is unavailable, and sends a web page instead of JSON. We write
   the rare answers like this one by hand.
7. Next, the tests with WireMock. At the top, the test makes a WireMock server on a free port, with the recordings kept
   beside the tests. Before each test it starts, and after each test it stops. The client can't tell it from the
   supplier, so the tests need no network and no account.
8. The first two tests ask for a known postcode, and for an unknown one. The known postcode must give Leeds. The unknown
   one must give no town at all, not an empty one.
9. The third test asks for the postcode whose recording is the outage. It keeps the error the client throws. That error
   must say the supplier answered 503. These replay tests are the ones that catch the client's bugs.
10. The second problem is not in the client at all. It's in the test tools, in how we make the recordings. The recording
    test starts 2 WireMock servers on free ports. The first plays the supplier, on this machine. The second is the
    recorder.
11. The stand-in supplier answers 2 postcodes. One gives a town, and one says the postcode is unknown. Each answer names
    a made-up person, with an email address, as a real supplier's answer might.
12. Now the recording itself. The recorder starts, pointed at the stand-in, and keeps the password token each question
    carries. Then the test asks the 2 postcodes, through the recorder.
13. The recorder notes a question just after it answers. So Awaitility waits, until the recorder has noted both. Only
    then does the test stop it.
14. Stopping the recorder hands over each recording. The masking step runs on each one, and the test saves the result to
    a file. Then it reads the file back, exactly as it was saved.
15. The masking test records and saves the 2 answers. Then it looks for the name, the email address and the token in the
    saved files. The list it finds must be empty.
16. The second check reads the name from each saved answer. Both must hold the same substitute. That proves the answers
    really named a person, and that a name repeated in two recordings still matches.
17. A second test checks the masking step on its own. It starts from a recording that holds every kind of password and
    key: a token and a key in the address, a password token, a cookie and a key in the headers, and a cookie in the
    answer.
18. The test masks that recording, then lists every credential left in it. Once masked, none of them may be left.
19. We run the tests against today's code, and two separate faults show up. [pause 1s] First, the client. The real
    service test is skipped, and the replay tests catch two bugs. An unknown postcode gives an empty town instead of
    none. And an outage gives a confusing error about JSON. [pause 1s] Second, the test tools. Today's masking step
    masks nothing. So the masking test finds the name, the email address and the token in the saved files, and the
    credentials test finds every kind of password and key.
20. The first fix is in the client. It keeps the supplier's answer, and checks its status code before reading it. Only a
    200, which means the postcode was found, gives a town.
21. A 404, which means the supplier doesn't know the postcode, gives no town. Any other answer throws an error that says
    the supplier is unavailable, with the status code it sent.
22. The second fix is in the test tools: the masking step. First, it drops the password token, and any cookie or key,
    from the question's headers and from the answer's. Then it removes any token from the recorded address.
23. After the headers, it masks the answer's body. Each field holding a name or an email address gets a keyed substitute
    in place of the real value.
24. Last comes the substitute itself: a short code from the value and a secret test key, with HMAC, a standard method
    that comes with Java. The same value always gives the same substitute, so repeated names still match. Without the
    key, there's no way back to the person. We run the same tests. [pause 1s] Every recorded answer is handled, and the
    saved recordings hold no personal data.
