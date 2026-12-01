# Narration: replacing hard-wired dependencies

One item per scene of [replacing-hard-wired-dependencies.scenes](replacing-hard-wired-dependencies.scenes). The intro
and closing slides have their own narration, in
[replacing-hard-wired-dependencies.slides.md](replacing-hard-wired-dependencies.slides.md). Written to be spoken.

1. Step one. Add Mockito to the version catalogue.
2. Step two. Add it as a test dependency of the lesson. Only the tests use it.
3. Here is the code under test, today's invoice. It takes the invoice's lines, each an amount in pence. The first line
   adds them up, to a total in pence.
4. The next line gets the exchange rate. It asks a singleton, the one and only live rate service, which calls the bank
   over the network. [pause 1s] What's missing is any way to choose the rates. They're hard-wired into the invoice, so a
   test can't swap them.
5. Last, it multiplies the pence by the rate, and rounds to the nearest whole euro cent. A half cent rounds up.
6. Now, the test. Mockito makes a stand-in for the exchange rates. It looks like any other rates to the invoice, but
   answers only what the test tells it.
7. Before each test, we tell it what to answer: one euro seventeen to the pound. So every test knows the rate, and it
   never changes.
8. The first test hands the stand-in to the invoice, with lines of 10 pounds and 2 pounds 50. 12 pounds 50 comes to
   1463 euro cents, rounding up the half cent.
9. The second test checks the edge: an empty invoice costs nothing.
10. We run the tests against today's invoice. Both tests fail with the same error, before they check a single number.
    Today's invoice has nowhere to take the stand-in, so it calls the live service. A test machine has no network, and
    no account for the bank.
11. Now the invoice after one small change. It takes its rates through its constructor, and keeps them. The invoice no
    longer chooses its rates. Whatever builds it does: the live rates, or a stand-in.
12. The adding up and the rounding stay the same. Only the line that gets the rate changes. It asks the rates the
    invoice was given, so in the test, it gets the stand-in's one euro seventeen.
13. We run the same test. [pause 1s] Every test passes, in about a second, with no network and no account.
