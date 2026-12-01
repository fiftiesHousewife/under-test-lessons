# Slides: feature flags

Sources: openfeature.dev (OpenFeature, a Cloud Native Computing Foundation project, Apache 2.0 licence; the Java SDK on
Maven Central as dev.openfeature:sdk since October 2022; its concepts: the evaluation API, clients that read a flag with
a default, and providers that supply the values; the Java SDK's in-memory provider); Pete Hodgson,
"Feature Toggles (aka Feature Flags)", martinfowler.com, 2017; Paul Hammant, "Branch by Abstraction", 2007.

## intro: Feature flags
- The problem: the new rules ship a €20 basket free
- The fix: test both ways
- The tool: OpenFeature
Picture: road
Say: This lesson covers feature flags: shipping new code behind a switch, and testing it with the switch both off and
  on. OpenFeature is a standard way for code to read its flags. We'll see new shipping rules that would give a basket
  of 20 euros free delivery. Then OpenFeature lets a test choose each side.

## intro: Our example: shipping costs
- Delivery costs €3.99, and is free from €50
- The old rules have run for years
- New rules, written for the same prices, wait behind a switch
Picture: basket
Say: Our example works out the shop's shipping costs. Delivery costs 3 euros 99, and it's free from 50 euros. The old
  rules have run for years. New rules, written to give the same prices, wait behind a switch, ready to be turned on.

## intro: What goes wrong with the flag on
- With the flag on, a basket of €20 ships free
- The new rules compare 50 euros with a price in cents
- Every test leaves the flag off
- So no test runs the new rules
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] With the flag switched on, a basket of 20 euros ships free. The new rules keep
  the threshold in euros, 50, but compare it with the basket's price in cents, 2000. And every test leaves the flag
  off, so no test runs the new rules. The bug waits for the day the shop switches them on.

## intro: OpenFeature reads the flags
- A standard way for code to read its feature flags
- The code asks a client for a flag, with a default
- A provider supplies the values: a flag service, or memory
- Tests use the in-memory provider, and set each flag
Picture: robot
Say: OpenFeature is a standard way for code to read its feature flags. The code asks an OpenFeature client for a flag's
  value, and gives a default, in case the flag isn't set. Behind the client sits a provider, which supplies the values.
  In production, that's a flag service. In tests, it's OpenFeature's in-memory provider, and the test sets each flag
  itself.

## intro: What the default tests cover
- The checkout and the old rules, inside the frame
- An in-memory provider, as a stub, with no flags set
- The new rules never run
Diagram: The default tests
Say: Here's what the default tests cover. The checkout, the OpenFeature client and the old rules are inside the frame.
  OpenFeature's in-memory provider stands in for the flag service, as a stub: a stand-in that gives fixed answers. Here
  it has no flags at all. So the flag stays off, and the new rules never run.

## intro: What the both-ways tests cover
- The checkout and both sets of rules, inside the frame
- The stub answers off, then on
- Each check runs against both sets of rules
Diagram: The both-ways tests
Say: Now the tests that run both ways. Both sets of rules are inside the frame. The same stub answers off for the first
  run of each test, and on for the second. So every check runs against the old rules and the new ones, and the mix of
  euros and cents shows.

Include: how-we-build

## closing: When to use feature flags
- To change old code in small, safe steps: branch by abstraction
- Test every flag both ways while both paths exist
- Remove the flag and the old code as soon as the new code has proved itself
Picture: map
Say: When should you use feature flags? [pause 1600ms] To change old code in small, safe steps, a pattern called branch
  by abstraction. Test every flag both ways, while both paths exist. And remove the flag, and the old code, as soon as
  the new code has proved itself.

## closing: Where the ideas came from
- Paul Hammant named branch by abstraction in 2007
- Pete Hodgson's article on feature toggles, in 2017, sorted flags into kinds
- OpenFeature is an open standard for flags, hosted by the Cloud Native Computing Foundation
Picture: book
Say: Paul Hammant named branch by abstraction in 2007. Pete Hodgson's article on feature toggles, in 2017, sorted flags
  into kinds and warned about their cost. And OpenFeature is an open standard for flags, hosted by the Cloud Native
  Computing Foundation, so code isn't tied to one flag service.

## closing: Find out more
- https://openfeature.dev — OpenFeature, with its Java software development kit (SDK)
- https://martinfowler.com/articles/feature-toggles.html — Feature Toggles, by Pete Hodgson
- {lessons-repo}/tree/main/lessons/feature-flags — run this lesson yourself: its test code and examples
- Exercise: check the old and new rules agree on every basket up to €100; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the OpenFeature site, and Pete Hodgson's article on feature toggles. The links on
  screen also take you to this lesson's test code and examples, to run yourself. And try the exercise in the README:
  check that the old and new rules charge the same for every basket up to 100 euros.
