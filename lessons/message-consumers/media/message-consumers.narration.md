# Narration: message consumers

One item per scene of [message-consumers.scenes](message-consumers.scenes). The intro and closing slides have their own
narration, in [message-consumers.slides.md](message-consumers.slides.md). Written to be spoken.

1. Step one. Add 3 things to the version catalogue: Apache Artemis, the programming interface for JMS, and Mockito.
2. Step two. The shop's code compiles against the JMS interface alone. The tests get the whole broker, which runs inside
   the test, with no network and no container. Mockito is for the tests too, only for the hand-built message.
3. These are the example messages. We collected them by browsing the payments queue in a test environment. Browsing
   reads every message without taking any off the queue. Then we masked them: each customer has a substitute that stays
   the same. Line 6 is the old till's message, for order A 1003. Its amount is in dollars, 12 dollars 50, where the
   others give cents.
4. Here is the code under test, today's consumer. The highlighted line opens its session, and asks it to
   acknowledge each message automatically, as soon as it arrives. Acknowledging tells the broker it can forget the
   message.
5. After that comes the loop. It takes each waiting message from the queue, and hands it on to be recorded. By then the
   message is already acknowledged. The broker has forgotten it, before the book records the payment.
6. Then the payment goes to the book. When the book refuses it, or the message can't be read, the consumer logs a
   warning, and moves on. [pause 1s] That's the bug. Nothing puts the message back, so the payment is lost.
7. The fake payment book keeps payments in a list, in memory. The test names the orders it should be busy
   for. The first time the book gets a payment for one of them, it refuses, as a busy database would. After that, it
   records it.
8. This is a unit test with a hand-built message. Mockito makes a stand-in message, and we tell it the text to
   return: one good payment, for order A 1001.
9. The test hands that message straight to the consumer, and checks the book recorded the payment. It passes.
   [pause 1s] But it sends one good payment, once. It never sends the same payment twice. And there is no broker, so
   it can't tell when the consumer acknowledged the message, or what happens to one that fails.
10. That's where a real broker comes in, as a JUnit extension. Before each test, it starts Artemis, and after each
    test, it stops it. The consumer reaches it in memory, with no network, and the broker keeps nothing on disk.
11. It has the same set-up as production's broker. Each message gets 3 tries. After the third, the broker moves it to
    the dead-letter queue, a queue kept for messages that keep failing.
12. Each test class registers the broker in a field, so every test gets a fresh one.
13. And the strong tests. They send the example messages to the broker, and check what the consumer did. In the
    first, the payment book is busy once, for order A 1002. Then all the example messages go to the payments queue.
14. The consumer takes every waiting message from the broker. Then the test checks the orders the book recorded. Every
    readable payment must be there, A 1002 included, even though the book refused it once.
15. In the second, the unreadable message must end up in the dead-letter queue. The test browses that queue, so it
    reads the messages without taking them off.
16. The third sends the same payment, for order A 1001, twice. The book must record it once.
17. We run the tests against today's consumer. The unit test passes. On the broker, order A 1002 is lost, because the
    consumer acknowledged it before the book refused it. The payment sent twice goes in the book twice. And the
    dead-letter queue is empty, so the unreadable message has vanished without a trace.
18. Next, the fix. The consumer's session is now transacted. Nothing is acknowledged until the consumer says so.
19. Inside the loop, the consumer hands the message on to be recorded. Only once the book has the payment does it
    commit, and the broker forgets the message.
20. If recording fails, it rolls back instead. The message goes back on the queue, and the broker delivers it again.
    After the third try, the broker moves it to the dead-letter queue.
21. So a message can arrive twice, and the consumer records a payment only if the book doesn't have it already. We run
    the same tests. [pause 1s] Nothing is lost, and nothing goes in the book twice.
