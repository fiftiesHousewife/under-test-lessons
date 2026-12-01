# Slides: replacing hard-wired dependencies

Sources: site.mockito.org and github.com/mockito/mockito (MIT licence; started by Szczepan Faber in 2008, building on
EasyMock); github.com/powermock/powermock (no release since 2020); Mockito 5 documentation (static and constructor
stand-ins built in).

## intro: Replacing hard-wired dependencies
- The problem: the invoice can't be tested
- The fix: pass the rates in
- The tool: Mockito
Picture: road
Say: This lesson covers replacing hard-wired dependencies, so a class can be tested at all. We'll see an invoice that
  can't be tested, because it fetches its own exchange rates. Passing the rates in fixes it. Mockito is a library that
  makes stand-ins, and it makes one for the test.

## intro: Our example: an invoice in euros
- Lines are priced in pounds, in pence
- The total is charged in euros, at today's exchange rate, to the nearest cent
- The rate comes from the bank's live rate service
Picture: statement
Say: Our example is an invoice. The lines are priced in pounds, in pence, and the total is charged in euros, at today's
  exchange rate, rounded to the nearest cent. And the rate comes from the bank's live rate service, over the network.

## intro: Why the invoice can't be tested
- Today's invoice fetches its own exchange rate
- It asks the one and only live rate service
- A test machine has no network, and no account at the bank
- So the test fails before it checks a single number
Picture: magnifier
Say: So why can't the invoice be tested? [pause 1600ms] Today's invoice fetches its own exchange rate. It asks the
  one and only live rate service, which calls the bank. A test machine has no network, and no account at the bank. So
  the test fails before it checks a single number. Code that reaches for what it needs, instead of being given it,
  has a hard-wired dependency.

## intro: What today's test covers
- The invoice, the live rates and the bank, inside the frame
- The test has nowhere to hand over its own rates
- So the bank is part of every test
Diagram: Today's test
Say: Here's what today's test covers. The invoice is inside the frame, and so are the live rates and the bank's
  service. The test has rates of its own to offer, but nowhere to hand them over. So every test of the invoice needs
  the bank.

## intro: Mockito makes stand-ins
- A library that makes stand-ins for interfaces and classes
- The test tells the stand-in what to answer
- Here, a stub: always 1.17 euros to the pound
Picture: robot
Say: Mockito is a library that makes stand-ins for Java interfaces and classes. The test tells the stand-in what to
  answer. Here, it's a stub, a stand-in that gives fixed answers. It always answers one euro seventeen to the pound.

## intro: The fix: pass the rates in
- The invoice takes its rates through its constructor
- Whatever builds the invoice chooses them
- The shop passes the live rates, and the test a stand-in
- Handing a class what it needs is dependency injection
Picture: plug
Say: The fix is small. The invoice takes its rates through its constructor, and whatever builds the invoice chooses
  them. The shop passes the live rates. The test passes a stand-in. [pause 600ms] Handing a class what it needs, rather
  than letting it fetch it, is called dependency injection.

## intro: What the test of the fix covers
- The invoice alone, inside the frame
- A Mockito stub in place of the live rates and the bank
- No network, and the same rate every time
Diagram: The test of the fix
Say: Now the test of the fix. Only the invoice is inside the frame. A Mockito stub stands in for the live rates and
  the bank. So the test needs no network, gets the same rate every time, and checks the invoice's own arithmetic.

Include: how-we-build

## closing: When to replace a hard-wired dependency
- Before changing old code that calls a service, a clock, the file system or a static helper
- Make the smallest change: a constructor parameter, and whatever builds the class chooses what to pass
- Time is a dependency too: pass in a Clock, never ask for the time
Picture: map
Say: When should you replace a hard-wired dependency? [pause 1600ms] Before changing old code that calls a service, a
  clock, the file system, or a static helper. Make the smallest change you can: a constructor parameter. Whatever builds
  the class chooses what to pass it. And remember that time is a dependency too: pass in a clock, rather than asking for
  the time.

## closing: Where Mockito came from
- Started by Szczepan Faber in 2008, building on EasyMock
- Free under the MIT licence
- One of the most used Java libraries
- PowerMock used to fake statics
- It is no longer maintained, and Mockito does it now
Picture: book
Say: Szczepan Faber started Mockito in 2008, building on an older library called EasyMock. It is free under the MIT
  licence, and is one of the most widely used Java libraries. Old projects may use PowerMock to fake static calls.
  PowerMock is no longer maintained, and Mockito can do that now, though passing dependencies in is better still.

## closing: Find out more
- https://site.mockito.org — Mockito, with its documentation
- {lessons-repo}/tree/main/lessons/replacing-hard-wired-dependencies — run this lesson yourself: its test code and examples
- Exercise: make the stand-in act like the bank's service timing out; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the Mockito documentation. The links on screen also take you to this lesson's test
  code and examples, to run yourself. And try the exercise in the README: make the stand-in act like the bank's service
  timing out, and check the invoice passes the error on.
