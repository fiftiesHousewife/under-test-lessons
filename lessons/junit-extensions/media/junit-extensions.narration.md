# Narration: JUnit extensions

One item per scene of [junit-extensions.scenes](junit-extensions.scenes). The intro and closing slides have their own
narration, in [junit-extensions.slides.md](junit-extensions.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Extensions are part of it, so there is
   nothing more to add.
3. Here is a line on a shop receipt. It reads two of the shop-wide settings: whether prices include VAT, and the VAT
   rate. Any code in the program can change them.
4. The code under test is today's trade invoice. A trade customer's price leaves VAT out. So its first step
   switches the shop-wide setting for VAT off.
5. Then it hands the item to the receipt's line, which reads that setting, and returns what the receipt writes.
   [pause 300ms] It never switches the setting back. Every receipt written after it leaves VAT out.
6. These are tests with set-up by hand, the way many old tests do it. They set the shop's settings once, before all
   the tests: prices include VAT, at 20%. Nothing ever puts them back.
7. The example fixes the order the tests run in, so we get the same result every time. The trade invoice test runs
   first, and checks its line: 100 pounds plus VAT. It passes, and leaves VAT switched off.
8. The receipt test runs second. It expects 120 pounds, the price with VAT. But VAT is still switched off, so it gets
   100 pounds plus VAT. [pause 600ms] The bug is in the trade invoice. The set-up by hand is why the failure lands on
   the receipt.
9. Next, the extension itself. It's a class with 2 methods that JUnit calls back, one before each test and one after.
   It also holds the shop's standard settings: prices include VAT, at 20%.
10. Before each test, it saves the settings as they are, in a store JUnit keeps for it. Then it sets the standard
    ones.
11. After each test, it puts back what was there. Then it fails the test if it left any setting changed, saying which
    one. So no test can pass while it leaks a change.
12. The same two tests, with no set-up of their own. One line, JUnit's extend with annotation, asks JUnit to use the
    extension. It's written once, and any test class can do the same.
13. We run both sets of tests against today's trade invoice. The tests set up by hand blame the receipt, whose code is
    fine. The failure shows only when the tests run in that order. Here the order is fixed. In a real project it isn't,
    so the failure comes and goes. The real culprit, the trade invoice, passes. With the extension, the trade invoice
    test fails, and names the setting it left changed: it was true, and is now false. And the receipt test passes,
    because the extension put the settings back.
14. Now the trade invoice that writes its price without VAT itself, and leaves the settings alone. We run the same
    tests. [pause 1s] Every test passes.
