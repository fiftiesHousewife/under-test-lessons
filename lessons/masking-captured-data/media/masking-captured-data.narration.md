# Narration: masking captured data so tests still work

One item per scene of [masking-captured-data.scenes](masking-captured-data.scenes). The intro and closing slides have
their own narration, in [masking-captured-data.slides.md](masking-captured-data.slides.md). Written to be spoken.

1. Here are the 2 files. Ada Brennan's orders are on rows 2, 4 and 7, each with the same email address and account
   number. In the payments, rows 2 and 4 carry that account number, which joins her orders to her payments. And the
   notes are free text, typed by the customers.
2. This is the code under test: the shop's two reports. The first counts each customer's orders. It groups the orders
   by email address, so two orders with the same address belong to one customer. Then it lists the counts, largest
   first.
3. The second report adds up each account's orders, and each account's payments. It takes one from the other, and
   keeps the accounts that still owe money, or paid too much. Both totals are grouped by account number. So this
   report only works while the same account has the same number in both files.
4. These are the tests of the reports. They don't run on the real day. They run on the masked copy of it, made fresh
   for each test. The first test expects the day's real answer: Ada placed three orders, Omar two, and the others one
   each.
5. The balances come next. The second test expects the real ones. Ada's account still owes 640 pence, and Lin paid 500
   too many. Both answers depend on telling customers and accounts apart.
6. And this is how the test data is made today, starting with the orders. The name, the email address and the account
   number all become one word: removed. Every customer now looks the same. [pause 1s] What's missing is the note.
   There's no rule for the free text a customer types on an order, so it goes through as it is.
7. The payments get the same treatment. The account number and the card number become the word removed too. So every
   order and every payment lands on one account. The masking makes the tests' data, so it lives with the tests,
   never in the code under test.
8. Before the tests use the data, a guard checks it. The guard is not a test of the shop's code. Its first line gets
   the customers' names from the day before masking, so it can look for them afterwards.
9. Then the guard scans every field of the masked day, including fields with no rule. It expects no findings at all.
   When there are some, each one says the file, the row and the field.
10. Below are the shapes of personal numbers it looks for: card and account numbers, sort codes, phone numbers, Social
    Security and National Insurance numbers, ZIP codes and postcodes. It looks for email addresses and the customers'
    names as well.
11. We run the tests on today's test data. Every customer now has the same name: removed. So both reports' tests
    fail. The first counts one customer with 7 orders, instead of 4 customers. The second finds one account owing 140
    pence, instead of one owing 640 and one 500 in credit. And the guard finds an email address and a name, left in
    the notes.
12. The fix uses keyed substitutes, and they start with a key. The lesson's key is a fixed one. A real key comes from
    outside, such as your company's secret store, and stays apart from the masked files.
13. Next, the keyed substitutes. We ask Java for HMAC, a way of mixing a value with a secret key. And we give it the
    key.
14. For each value, HMAC mixes it with the key. Then we turn the start of the result into 16 capital letters. The same
    value and key always give the same letters. So a customer keeps one substitute everywhere, in both files.
15. The fixed test data starts with the orders. Every field that identifies a real person gets a keyed
    substitute, and each keeps its shape: a customer's name, an email address, an account number. The note gets the
    fixed word instead, because nothing joins on it.
16. In the payments, the account number gets the same substitute as in the orders, so payments still join their
    orders. The card number gets the fixed word. We run the same tests. [pause 1s] The reports' tests get the day's
    real answers, and the guard finds nothing personal.
