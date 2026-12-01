# Narration: behaviour written down as examples

One item per scene of [behaviour-as-examples.scenes](behaviour-as-examples.scenes). The intro and closing slides have
their own narration, in [behaviour-as-examples.slides.md](behaviour-as-examples.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue: its bill of materials, which keeps every JUnit module at one
   version, and JUnit Jupiter, the part tests are written with.
2. Step two. Add JUnit Jupiter to the tests. Most builds have it already. It brings parameterised tests with it, so
   there is nothing more to add.
3. Here is the code under test, today's refund rules, as the tills run them. First, it counts the days between buying
   and returning. Then it decides whether the item came back in time. In time means fewer than 30 days.
4. Next comes the answer. If the item came back in time, with a receipt, the customer gets a refund to their card. In
   time without a receipt, or late with one, they get store credit. Late without a receipt, nothing. [pause 600ms] So
   day 30 counts as late, and that one comparison decides it.
5. These are the weak tests, written by reading the code. Returned after 5 days with a receipt, the item gets a refund
   to the card. After 60 days, store credit.
6. The other two try the same days without a receipt: store credit, then nothing. [pause 600ms] Every one is far from
   the 30 day boundary. No test tries day 30, or day 31. So the tests agree with the code, whatever it does at the
   boundary.
7. The returns team owns the refund rules. They wrote them down as 5 examples, in a table they can open in a
   spreadsheet. Each row has a name in their own words, the situation, and the one answer they expect. One says an item
   returned on the 30th day, with a receipt, gets a refund to the card.
8. The strong test reads the team's table. JUnit's parameterised test annotation runs it once for each row, and reports
   each run by the team's name for it. Below it, the file source annotation reads the rows, after the header.
9. Inside, the test only turns a row into a returned item: the day it was bought, the day it came back, and whether
   there's a receipt.
10. The last line compares the refund the code gives with the team's own words for it. So the code has to agree with the
    team, not the other way round.
11. We run the tests against today's code. The weak tests pass. One of the team's examples fails. Returned on the 30th
    day, with a receipt, the code gives store credit, but the team wrote refund to card. [pause 600ms] That is a
    question for the returns team, not a test to delete.
12. So we ask them. They confirm their example: the 30 days include the 30th day. We change the code to match. We run the
    same tests. [pause 1s] Every example passes, and we keep the table, as the written rules.
