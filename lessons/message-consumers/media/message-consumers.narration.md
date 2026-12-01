# Narration: message consumers

One item per scene of [message-consumers.scenes](message-consumers.scenes). The intro and closing slides have their own
narration, in [message-consumers.slides.md](message-consumers.slides.md). Written to be spoken.

1. Step one. Add 3 things to the version catalogue: Apache Artemis, the programming interface for JMS, and Mockito.
2. Step two. The shop's code compiles against the JMS interface alone. The tests get the whole broker, which runs inside
   the test, with no network and no container. Mockito is for the tests too, only for the hand-built message.
3. These are the example messages. We collected them by browsing the payments queue in a test environment. Browsing
   reads every message without taking any off the queue. Then we masked them: each customer has a substitute that stays
   the same. Line 6 is the old till's message, for order A 1003. Its amount is in dollars, 12 dollars 50, where the others
   give cents.
4. Here is the code under test, today's consumer. Its session acknowledges each message as soon as it arrives. That
   tells the broker to forget it, before the book records the payment. If recording fails, the consumer logs it, and
   moves on.
5. Here is the fake payment book. It keeps payments in a list, in memory. The test names the orders it should be busy
   for. The first time the book gets a payment for one of them, it refuses, as a busy database would. After that, it
   records it.
6. This is a unit test with a hand-built message. It hands the consumer one good message, and checks the book recorded
   the payment. It passes. But there is no broker, so it can't tell when the consumer acknowledged the message, or what
   happens to one that fails.
7. Now, a real broker, as a JUnit extension. Before each test, it starts Artemis, and after each test, it stops it.
   The consumer reaches it in memory, with no network, and the broker keeps nothing on disk. It has the same set-up as
   production's broker. Each message gets 3 tries. After the third, the broker moves it to the dead-letter queue.
8. Each test class registers the broker in a field, so every test gets a fresh one.
9. And the strong tests. They send the example messages to the broker, and check what the consumer did. In the first,
   the payment book is busy once, for order A 1002. The book must still record every payment.
10. In the second, the unreadable message must end up in the dead-letter queue. The test browses that queue, so it
    reads the messages without taking them off.
11. The third sends the same payment, for order A 1001, twice. The book must record it once.
12. We run the tests against today's consumer. The unit test passes. On the broker, order A 1002 is lost, because the
    consumer acknowledged it before the book refused it. The payment sent twice goes in the book twice. And the
    dead-letter queue is empty, so the unreadable message has vanished without a trace.
13. Next, the consumer with a transacted session. It commits each message only after the book records the payment. If
    recording fails, it rolls back, and the broker delivers the message again.
14. So a message can arrive twice, and the consumer records a payment only if the book doesn't have it already. We run
    the same tests. [pause 1s] Nothing is lost, and nothing goes in the book twice.
