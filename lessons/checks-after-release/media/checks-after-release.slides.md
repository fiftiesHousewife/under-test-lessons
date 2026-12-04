# Slides: checks after release

Sources: rest-assured.io and github.com/rest-assured/rest-assured (Apache 2.0 licence; created by Johan Haleby; earliest
versions on Maven Central, as com.jayway.restassured, published December 2010; connectTimeout and readTimeout on
HttpClientConfig in REST Assured 6); junit.org, the JUnit user guide (tags, and filtering by tag); Beyer, Jones,
Petoff and Murphy, Site Reliability Engineering (O'Reilly, 2016), chapter 8, Release Engineering, and chapter 17,
Testing for Reliability (production tests, configuration tests and canary tests), at sre.google/sre-book.

## intro: Checks after release
- The problem: every test passed, and the release is broken
- The fix: check the released service, as a customer would
- The tool: REST Assured, with a JUnit tag
Picture: road
Say: This time, we look at checks after release: a few checks run against a service once it's released, to ask it
  what its customers would ask. [pause 1s] We'll see a release that passes every test in the build, and still sells
  nothing. Then a handful of read-only checks, written with REST Assured, find it within seconds.

## intro: Our example: a tea shop
- A web service lists the shop's teas, with prices
- Earl Grey, Assam and Sencha are always for sale
- Each release starts from its own settings file
- The settings name the price list, and when delivery is free
Picture: basket
Say: Our example is a tea shop's web service. It lists the shop's teas, each with its price. Earl Grey, Assam and
  Sencha are always for sale. Each release of the service starts from its own settings file. The settings name the
  file that holds the price list, and the basket size from which delivery is free.

## intro: What went wrong in the release
- The release renamed the price list
- Its settings file still has the old name
- The shop starts with no teas and no prices
- The build's tests pass, and the health page says UP
Picture: magnifier
Say: So what went wrong in today's release? [pause 1600ms] The release renamed the file that holds the price list.
  The settings file still has the old name. So the shop starts with no teas, and no prices. Every test in the build
  passes, because the tests use the build's own settings. And the health page, the only check after release today,
  says the service is up.

## intro: What the build's tests cover
- The whole service, inside the frame
- The build's own settings, in place of the release's
- The release's settings never run
Diagram: The build's tests
Say: Here's what the build's tests cover. The whole service is inside the frame. But the tests start it with the
  build's own settings, in place of the release's. So the settings file that ships with the release never runs in
  the build at all.

## intro: What the checks after release cover
- The released service, as it really started
- Its own settings, and its own price list
- Only reading, from outside, by its address
Diagram: The checks after release
Say: Now the checks after release. They run against the released service, as it really started, with its own
  settings and its own price list. They only read, and they reach it from outside, by its address, as a customer's
  browser would.

## intro: Checks that are safe in production
- Ask what a customer would ask
- Read only: never an order or a payment
- Check what is always true, not exact prices
- A few checks, a few seconds each
Picture: checklist
Say: Checks after release run against production, so they follow a few rules. They ask what a customer would ask.
  They only read, and never place an order or take a payment. They check what is always true there, such as a tea
  that is always for sale having a price, and not an exact price that may change. And they are few and quick, a few
  seconds each.

## intro: A tag keeps them apart
- JUnit's @Tag labels the checks after release
- The build's tests leave the tag out
- A task of their own runs them, given the release's address
Picture: tag
Say: A JUnit tag keeps the checks apart from the build's tests. The tag is a label on a test class. The build's tests
  leave out every class with the tag. A task of their own runs the tagged checks, and is given the release's address
  when it runs.

Include: how-we-build

## closing: When to check after a release
- After every release of a service people rely on
- As the last step of the release, failing it
- Release to a few users first where you can, and check there
Picture: map
Say: When should you check after a release? [pause 1600ms] After every release of a service people rely on. Run the
  checks as the last step of the release, and let a failure fail it. And where your platform allows it, release to a
  few users first, and run the same checks there. That's called a canary release.

## closing: Where the idea came from
- Smoke tests: switch it on, and check it works at all
- Site Reliability Engineering: production tests and canaries
- REST Assured: by Johan Haleby, free under the Apache licence
Picture: book
Say: The idea is an old one. A smoke test switches a new thing on, and checks that it works at all. Google's book,
  Site Reliability Engineering, describes tests that run against production, and canary releases. REST Assured is a
  Java library for testing web services. Johan Haleby created it, and it's free under the Apache licence.

## closing: Find out more
- https://rest-assured.io — REST Assured, with its user guide
- https://sre.google/sre-book/testing-reliability/ — Site Reliability Engineering, on testing for reliability
- {lessons-repo}/tree/main/lessons/checks-after-release — run this lesson yourself: its checks and examples
- Exercise: check the delivery charge too; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the REST Assured user guide, and the chapter on testing in Site Reliability
  Engineering. The links on screen also take you to this lesson's checks, to run yourself. And try the exercise in
  the README. Today's release has a second mistake, and one more check finds it.
