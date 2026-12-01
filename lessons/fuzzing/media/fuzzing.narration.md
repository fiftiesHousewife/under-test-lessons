# Narration: fuzzing

One item per scene of [fuzzing.scenes](fuzzing.scenes). The intro and closing slides have their own narration, in
[fuzzing.slides.md](fuzzing.slides.md). Written to be spoken.

1. Step one. Add Jazzer's JUnit support to the version catalogue.
2. Step two. Add it to the lesson, as a test dependency: only the tests fuzz.
3. Step three. Jazzer watches which code each input reaches through a Java agent. An agent is a jar that Java starts
   before the program, so it can watch each class as it loads. Jazzer can attach its agent to a running test, but
   locked-down machines refuse that. So the build makes a small jar instead. It holds nothing but a manifest, naming
   the class that starts the agent, and pointing at Jazzer's own jar.
4. Step four. The test runs share one set-up. Each one starts Java with that jar as its agent, already in place. A few
   settings keep Java's warnings off screen. And each run clears the inputs an earlier search found, so it starts from
   the kept ones alone. The ordinary test task uses this set-up, so every test run replays the kept inputs.
5. Step five. The fuzz task. It runs only the fuzz test, with the same set-up. And it sets one environment variable,
   which turns Jazzer's search on. Without it, Jazzer only replays.
6. Here is the code under test, today's label reader. It splits the line at its semicolons, and refuses a line without
   3 fields. Then it takes the postcode's area, up to its space, and reads the weight as a number. A weight that isn't
   a number is refused too.
7. These are the reader's tests: a good label, a missing field, and a weight that isn't a number. Every line is one a
   person typed, so every postcode has its space. All 3 pass.
8. And this is the fuzz test. Jazzer's fuzz test annotation marks it, with a limit of 30 seconds. Jazzer hands it
   bytes, which become a line. The reader may read the line, or refuse it. Any other exception fails the test. That's
   the whole contract, written once, for every input there is.
9. We fuzz today's reader. [pause 1s] In a few hundred tries, under a second, Jazzer finds a line that crashes it: a
   few bytes that aren't even text, and 2 semicolons with nothing between them. The postcode is empty, so it has no
   space, and taking the area runs off the end. A person wouldn't type that line. A file from another system could
   hold it tomorrow.
10. Jazzer saved that line beside the test, and we keep it there, so every ordinary test run replays it. The example
    tests pass. The replayed line fails, and names the exception.
11. Here is the fixed reader. A postcode without a space is refused, with the reason, and so is a weight the courier
    won't take. We run the tests. [pause 1s] The kept line is refused now, as the contract asks, and every test
    passes.
