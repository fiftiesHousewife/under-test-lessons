# Narration: Mockito well used

One item per scene of [mockito-well-used.scenes](mockito-well-used.scenes). The intro and closing slides have their own
narration, in [mockito-well-used.slides.md](mockito-well-used.slides.md). Written to be spoken.

1. Step one. Add Mockito to the version catalogue. Version 5 runs on Java 11 or later, and can stand in for final
   classes without any extra setting.
2. Step two. Add Mockito's core library to the lesson, as a test dependency, because only the tests make stand-ins. On
   Java 21 and later, Mockito's documentation asks the build to hand its agent to the test run, rather than let it
   attach itself. The comment below says where the lesson's build does that.
3. The shop reaches the card provider through an interface of its own, called card payments. It is the one place money
   leaves the shop. So this interface, and not the provider's library, is what the tests will replace.
4. Here is the code under test, today's refunds. It finds the order in the order book. Then it works out the price
   of the items that came back. That price is what it reports, at the end.
5. Look at the line in between. It sends the card a refund of the whole order's total, not the price it has just
   worked out. So the receipt says 12 dollars 50, and the card gets 37 dollars 50.
6. Next, the weak test. Everything around the refunds is a mock, made with Mockito: the order book, and the card
   payments. The test tells the order book what to answer when the code asks for the order.
7. Then it asks for a refund of the mug, and checks two calls. Did the code ask the order book for the order? And did
   it send some refund? Those checks repeat the code, line by line, so they agree with its mistakes. And any refund
   will do, whatever its amount.
8. And the strong test. The order book is a fake, a small working stand-in: a map holding a real order, with nothing
   to stub. So the test doesn't repeat the code, by telling a mock what to answer.
9. Calling Mockito's mock method makes the one stand-in, for card payments, where money leaves. Next to it sits an
   argument captor, which catches the value the code passes to a mock.
10. The test asks for a refund of the mug. When it checks that a refund went to the card, the captor catches the
    refund the code really sent. Then the test checks that refund's card, and its exact amount: 1250 cents, the mug's
    price. It checks the amount the code reports, too. [pause 1s] The exact amount is what catches a wrong refund.
11. We run the tests against today's refunds. The weak test passes. The strong test fails. The refund sent to the card
    was 3750 cents, when only the mug, at 1250 cents, came back.
12. Now the refunds that send the price of the returned items. We run the same tests. [pause 1s] Every test passes. And
    the strong test would keep passing if we tidied the code, because it checks what the code sent, not how.
