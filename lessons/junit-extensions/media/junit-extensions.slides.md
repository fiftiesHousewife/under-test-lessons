# Slides: JUnit extensions

Sources: junit.org and the JUnit user guide (the extension model, in contrast to JUnit 4's runners and rules; test
lifecycle callbacks; keeping state in extensions; JUnit 5 in 2017; JUnit 6 is the current generation), and JUnit 4's
release notes for version 4.7 (rules, such as TemporaryFolder and ExternalResource).

## intro: JUnit extensions
- The problem: A fine receipt fails its test
- The fix: guard settings around each test
- The tool: JUnit
Picture: road
Say: A JUnit extension is code that runs around every test, and here it puts shared settings back afterwards. We'll see
  one test break another by leaving a setting changed, and an extension that guards the settings.

## intro: Our example: a shop's settings
- Old systems often keep settings shared by the whole program
- Our shop's settings say whether prices include VAT, and the VAT rate
- Receipts read them
- Trade invoices show prices without VAT
Picture: switch
Say: Our example is a shop. Like many old systems, it keeps settings shared by the whole program. They say whether
  prices include VAT, and what the VAT rate is. Shop receipts read those settings. Trade invoices, for business
  customers, show prices without VAT.

## intro: One test breaks another
- The trade invoice switches VAT off, and leaves it off
- The receipt test runs next, and gets £100 + VAT, not £120
- The receipt's code is fine, but its test fails
- Only when the tests run in that order
Picture: magnifier
Say: So what goes wrong? [pause 1600ms] Today's trade invoice switches the shop's VAT setting off, and never switches
  it back. The tests set the settings once, by hand, and never put them back either. So the receipt test, which runs
  next, gets 100 pounds plus VAT, not 120 pounds. The receipt's code is fine, but its test fails. And it fails only
  when the tests run in that order.

## intro: How a JUnit extension works
- A small class that JUnit calls around each test
- Before each test, it sets the shared settings up
- After each test, it puts them back, and checks them
- @ExtendWith puts it on any test class
Picture: robot
Say: The fix is a JUnit extension. An extension is a small class that JUnit calls around each test. Before each test,
  it sets the shared settings up. After each test, it puts them back, and fails the test that left them changed.
  Written once, it goes on any test class, with one annotation.

## intro: Tests set up by hand
- The trade invoice and the receipt, inside the frame
- The shop's settings, outside it, shared by every test
- Set once, and never put back
Diagram: Set up by hand
Say: Here's what the tests set up by hand cover. The trade invoice and the receipt are inside the frame. The shop's
  settings sit outside it, shared by every test in the run. The tests set them once, before they start, and never put
  them back. So whatever one test leaves changed, the next one gets.

## intro: Tests with the extension
- The same code, inside the frame
- The settings come inside it too
- Standard before each test, checked after it
Diagram: With the extension
Say: With the extension, the frame grows. The settings come inside it, because the extension sets them up before each
  test, and checks them after it. A test that leaves a setting changed fails, by name. And the next test starts from
  the standard settings again.

Include: how-we-build

## closing: When to use an extension
- When many test classes repeat the same set-up and clean-up: settings, clocks, folders, data
- In old code with shared state, to find which test leaves it changed
- Look for one that exists first: JUnit's own temporary folder is an extension
Picture: map
Say: When should you write an extension? [pause 1600ms] When many test classes repeat the same set-up and clean-up, for
  settings, clocks, folders, or test data. In old code with shared state, to find out which test leaves it changed. And
  look for one that already exists first. JUnit's own temporary folder is an extension.

## closing: Where it came from
- JUnit 4 had runners and rules for this
- JUnit 5, in 2017, replaced them with one extension model
- JUnit 6 is the current generation
Picture: book
Say: JUnit 4 had runners and rules for this, such as the temporary folder rule. JUnit 5, in 2017, replaced them with one
  extension model. JUnit 6 is the current generation.

## closing: Find out more
- https://docs.junit.org/current/extensions/overview.html — JUnit's user guide on extensions
- https://junit.org — JUnit
- {lessons-repo}/tree/main/lessons/junit-extensions — run this lesson yourself: its test code and examples
- Exercise: a delivery note that puts the VAT rate back wrong; the README has the steps and the answer
Picture: globe
Say: To find out more, read the JUnit user guide's section on extensions. The links on screen also take you to this
  lesson's test code and examples, to run yourself. And try the exercise in the README: a delivery note that puts the
  VAT rate back to the standard rate, whatever it was before. Only a test that checks the rate itself finds that.
