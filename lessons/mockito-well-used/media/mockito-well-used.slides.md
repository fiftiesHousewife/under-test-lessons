# Slides: Mockito well used

Sources: Mockito's documentation (javadoc.io, mockito-core 5.24.0: "Capturing arguments for further assertions (Since
1.8.0)", with the advice to use ArgumentCaptor with verification, not stubbing; the inline mock maker the default since
5.0.0, which needs Java 11 or later; the Java agent set up explicitly on Java 21 and later); Mockito's wiki page
"How to write good tests" (don't mock a type you don't own, don't mock value objects, don't mock everything);
site.mockito.org and github.com/mockito/mockito (MIT licence; started by Szczepan Faber in 2008); Martin Fowler, "Mocks
Aren't Stubs" (martinfowler.com), for mocks, stubs and fakes.

## intro: Mockito well used
- A mug at $12.50 comes back
- The card gets $37.50
- Every test passes
Picture: road
Say: We're going to look at using Mockito well. Mockito is a library that makes stand-ins for objects in a test. Used
  well, it stands in only at the edge where the code reaches the outside world. [pause 600ms] Here is what that
  catches. A customer returns a mug that cost 12 dollars 50. The card gets 37 dollars 50 back. And every test passes.

## intro: Our example: refunds for returned items
- A customer orders a mug at $12.50 and a teapot at $25
- The mug comes back, so $12.50 goes back to the card
- The shop looks the order up in its order book
- The money leaves through the card provider
Picture: basket
Say: Our example is a shop's refunds. A customer orders a mug at 12 dollars 50, and a teapot at 25 dollars. The mug
  comes back, so 12 dollars 50 should go back to the card the order was paid with. The shop looks the order up in its
  order book. And the money leaves the shop through the card provider.

## intro: Why every test passes
- Today's code works out the mug's price
- Then it sends the card the whole order's total
- The tests replace everything, and check the calls
- Any refund passes, whatever its amount
Picture: magnifier
Say: So why does every test pass? [pause 1600ms] Today's code works out the price of the mug. Then it sends the card
  the whole order's total instead. The tests replace everything around the refunds with Mockito stand-ins, and check
  that the calls were made. A refund went to the card, whatever its amount, so they pass.

## intro: Mocks, stubs and fakes
- A stub gives fixed answers
- A mock records its calls, so the test can check them
- A fake is a small working version, such as a map of orders
- Mockito makes stubs and mocks
Picture: twins
Say: A stand-in comes in a few kinds. A stub gives fixed answers. A mock records how it was called, so the test can
  check the calls. A fake is a small working version of the real thing, such as a map that holds real orders. Mockito
  makes stubs and mocks. A fake needs no library.

## intro: Where a mock belongs
- Only for an interface the shop owns
- Only at an edge, such as where money leaves
- A fake for what the code reads, such as the order book
Picture: door
Say: Where does a mock belong, then? [pause 1600ms] Mockito's own advice is to mock only types you own. So the shop
  wraps the card provider's library in an interface of its own. And a mock goes only at an edge, such as the place
  where money leaves the shop. For what the code reads, such as the order book, a small fake is clearer than a stub.

## intro: Argument captors
- A captor catches what the code really passed to the mock
- The test then checks it, field by field
- Here: the card, and the amount refunded
Picture: camera
Say: Mockito's argument captor does the checking. When the test checks that the mock was called, the captor catches
  what the code really passed it. Then the test can check that value exactly. Here, it checks the card, and the amount
  refunded.

## intro: What the weak test covers
- The refunds, inside the frame
- A Mockito mock for the order book, and one for card payments
- Any refund satisfies it
Diagram: The weak test
Say: Here's the weak test. The refunds are inside the frame. A Mockito mock stands in for the order book, and the test
  tells it what to answer. Another stands in for card payments, and accepts any refund. So the wrong amount is inside the
  frame, and nothing checks it.

## intro: What the strong test covers
- The same refunds, inside the frame
- A fake order book, holding a real order
- One mock, where money leaves, with a captor
Diagram: The strong test
Say: And the strong test. The same refunds are inside the frame. A fake order book holds a real order, so there's
  nothing to stub. The one mock sits where money leaves, at card payments. Its captor catches the refund the code really
  sent, and the test checks its exact amount. That check is what catches the wrong refund. The fake order book is there
  so the test doesn't tell a mock what to answer, repeating the code.

Include: how-we-build

## closing: Mockito or a fake: when to use each
- Make stand-ins only for interfaces you own, at the edges: payments, messages, mail
- Check results
- Capture what crosses the edge and check it exactly
- For something the code reads and writes a lot, such as a store or a queue, a fake is better
Picture: map
Say: When should you reach for Mockito? [pause 1600ms] Make stand-ins only for interfaces you own, at the edges of your
  code, such as payments, messages and mail. Check results. Capture what crosses the edge, and check it exactly. And for
  something your code reads and writes a lot, such as a store or a queue, a small fake is better than a mock.

## closing: Where Mockito came from
- Started by Szczepan Faber in 2008
- Free and open source, under the MIT licence
- Argument captors since version 1.8
- Mockito 5 can stand in for final classes by default
Picture: book
Say: Szczepan Faber started Mockito in 2008. It is free and open source, under the MIT licence. Argument
  captors arrived in version 1.8. And since Mockito 5, it can stand in for final classes too, without any extra setting.

## closing: Find out more
- https://site.mockito.org — Mockito, with its documentation
- https://github.com/mockito/mockito/wiki/How-to-write-good-tests — Mockito's advice on writing good tests
- https://martinfowler.com/articles/mocksArentStubs.html — Mocks Aren't Stubs
- {lessons-repo}/tree/main/lessons/mockito-well-used — run this lesson yourself: its test code and examples
- Exercise: check that a refused return sends no money to the card; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the Mockito documentation, and its own advice on writing good tests. Martin Fowler's
  article explains the kinds of stand-in. It is called Mocks Aren't Stubs. The links on screen also take
  you to this lesson's test code and examples, to run yourself. And try the exercise in the README: check that a refused
  return sends no money to the card at all.