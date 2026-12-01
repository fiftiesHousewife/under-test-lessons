# Narration: capturing what an old service receives and sends

One item per scene of [capturing-with-logbook.scenes](capturing-with-logbook.scenes). The intro and closing slides have
their own narration, in [capturing-with-logbook.slides.md](capturing-with-logbook.slides.md). Written to be spoken.

1. Step one. Add the technique's libraries to the version catalogue. Logbook has one version for its 4 modules.
   ApprovalTests compares each recording with a copy a person has checked, the approved file.
2. The old service has libraries of its own, and they belong to the example, not to the technique. It runs on Jetty 12.
   It calls the loyalty provider with Apache's HTTP client. And it writes its JSON with Jackson.
3. Step two. Add the modules the lesson needs. First come Logbook's core, its JSON filters, its servlet filter, and its
   hook for Apache's HTTP client 5. Below them come the old service's own libraries. Last, the tests get ApprovalTests.
4. Step three. A small task in the build file prints how a received file differs from its approved file, line by line.
   The test task runs it after every run. So a failed run shows the lines that changed, without opening any file.
5. Here is where Logbook hooks into the old service, to record from inside it. On the server, Logbook's servlet
   filter, a hook in the web server, sits in front of every request the service receives. In the loyalty client, its
   handler wraps every call the service sends. We give both the same Logbook.
6. Here is the code under test, today's capture set-up. It builds the Logbook that both hooks share, one setting to a
   line. The highlighted line is its header filter. It removes 4 headers that change on every run: the date, the host,
   the user agent and the length. Without it, no two recordings would match.
7. The next line is the sink, the part that writes. It turns each message into plain HTTP text, and hands it to the
   writer the test gives it. [pause 1s] Now, what's missing. Logbook hides the Authorization header by default. But a
   header filter of our own replaces that default, so the token goes through. And there's no body filter at all, so
   the customer's email address goes through too.
8. This is the weak test. Its first line asks the old service for one customer. It keeps everything Logbook recorded,
   as text.
9. Then come three checks. Is there an entry for the request the service received? Is there one for the call it sent
   the loyalty provider? And are both answers there? Each check only asks whether a line is there. None reads what the
   entries hold. So a token, or an email address, in the recording doesn't fail it.
10. Now, the strong tests. The first starts from a list of every secret in the example: the caller's token, the loyalty
    provider's key, and the customer's email. Each has a name, so a failure says which secret it found.
11. The test asks the old service for the same customer. Then it keeps the name of each secret the recording holds.
    The list must be empty. When it isn't, the failure names every secret in the recording.
12. The second strong test is one line. It hands the whole recording to ApprovalTests, which compares it with the
    approved file, line for line. When the two differ, the test fails, and ApprovalTests writes the new recording beside
    the approved file, as a received file. A person checks that file once, and approves it by renaming it as the
    approved file. The quiet reporter only stops ApprovalTests opening a comparison tool on the screen.
13. We run the tests against today's capture. The weak test passes. Both strong tests fail. The recording holds all
    3 secrets. ApprovalTests' message names the approved file and the received file it wrote beside it. And the
    approval summary shows the lines that differ: each XXX in the approved file is a real token in the received one. Both Authorization headers carry the real tokens, and both
    bodies carry the customer's real email address. Once a secret is in a log or a file, it is hard to take back.
14. Next, the fix: the filtered capture. It keeps our own header filter. On the highlighted line, it puts Logbook's
    Authorization filter back beside it. That filter writes XXX in place of each token.
15. The next line adds a body filter. In every JSON body, it replaces each email field with a made-up address that no
    real person uses. We run the same tests. [pause 1s] Every test passes, and the capture matches its approved file.
16. Last, the approved capture: the file a person checked, which the tests compare against. The service received the
    request with its token replaced by XXX. It sent the loyalty provider a request with the key hidden too, and a
    stand-in email address. Both answers follow. This file is safe to keep beside the tests. [pause 1s] When the service changes on purpose,
    a run writes a received file again. A person reads the difference, and if it's right, renames the received file as
    the approved one. The change to the approved file then goes into the pull request, for a reviewer to read.
