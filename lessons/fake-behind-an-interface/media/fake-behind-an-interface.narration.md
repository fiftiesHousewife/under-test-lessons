# Narration: fake behind an interface

One item per scene of [fake-behind-an-interface.scenes](fake-behind-an-interface.scenes). The intro and closing slides
have their own narration, in [fake-behind-an-interface.slides.md](fake-behind-an-interface.slides.md). Written to be
spoken.

1. Step one. Add Mockito and ArchUnit to the version catalogue. Mockito makes the stand-in for the mock test. ArchUnit
   checks the rule that keeps the connection code behind the interface.
2. Step two. Add both as test dependencies, since only the tests use them. The fake itself needs no library at all. It
   is ordinary code.
3. Let's start with the interface: a short list of what a queue can do. Its 2 methods send a message on a topic, and
   commit. The shop's code reaches the queue only through it, so a test can hand over a stand-in instead.
4. Behind the interface sits the real connection code. It implements the same 2 methods, over the queue's client
   library. Sending publishes the message, and committing commits the transaction. It needs a running queue, so it is
   tested on its own, against a real one, and kept as thin as this.
5. This ArchUnit rule keeps it that way. It reads the shop's compiled classes. No class outside the connection code may
   depend on the queue's client library. So every other class goes through the interface, and a test can always hand
   it the fake.
6. Here is the code under test, today's order placement. Its first line sends the order to the warehouse, on the
   orders topic. So far, the message is only waiting in the queue.
7. The next line commits. The queue delivers every message sent before a commit, so the warehouse message goes out.
   [pause 1s] Look at where the commit sits: in the middle, not at the end.
8. Only now does the code look at the amount. A big order gets a second message, for the fraud check. But it comes
   after the commit, and there's no commit after it. So the fraud check message is sent, and never delivered.
9. This is a test with a mock queue, made by calling Mockito's mock method. The mock only records the calls made. It
   holds and delivers no messages. The test places a big order.
10. Then come three checks: the warehouse message was sent, the fraud check message was sent, and the queue committed.
    Every one of those calls was made. The test never asks in what order. Mockito could check the order too. But then
    the test would repeat the queue's rule, that only messages sent before a commit are delivered. And every test
    would have to repeat it. That's why the late message went unnoticed.
11. Next, the fake queue, kept in memory. It implements the same interface. Sending adds the message to a list of
    waiting messages, one list for each topic. Nothing is delivered yet.
12. Committing moves every waiting message to the delivered lists, and empties the waiting ones. That is the queue's
    rule, written once, in a few lines of ordinary code.
13. And a test with the fake. It places the same kind of order: 15000 centimes, that's 150 francs. Big enough for a
    fraud check.
14. Its checks ask what was delivered, not which calls were made: one message to the warehouse, and one to the fraud
    check. The queue's rule lives in the fake, so the test never has to repeat it.
15. We run the tests against today's order placement. The mock test passes: every call was made. The fake test fails.
    It expected the order on the fraud checks topic, and found none, because the code sent that message after the
    commit. The architecture rule passes, since the bug is in when the code commits, not in what it uses.
16. Now the order placement that commits once, at the end. We run the same tests. [pause 1s] Both messages are
    delivered, and every test passes.
