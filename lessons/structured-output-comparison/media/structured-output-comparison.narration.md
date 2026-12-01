# Narration: comparing structured output

One item per scene of [structured-output-comparison.scenes](structured-output-comparison.scenes). The intro and closing
slides have their own narration, in [structured-output-comparison.slides.md](structured-output-comparison.slides.md).
Written to be spoken.

1. Step one. Add JSONUnit to the version catalogue. Jackson is there already. The code uses it to write the summary as
   JSON.
2. Step two. Jackson is an ordinary dependency, since the shop's own code uses it. JSONUnit is a test dependency of the
   lesson, and reads JSON with Jackson too.
3. The code writes an order summary as JSON, for the warehouse. It has a new id, and the time it was made, so those
   two fields are different on every run.
4. Here is the code under test, today's total. It adds up each line's price, and forgets how many were bought. So 4
   teas at 2 pounds 50, and 1 packet of biscuits at 1 pound 20, come to 3 pounds 70, not 11 pounds 20.
5. This is the loosened test. It only checks that three words are there, whatever the numbers are.
6. Now, a structured comparison, with JSONUnit, a library that compares JSON as a structure. The test asks for the
   same summary as the loosened test. It hands it to JSONUnit, with the JSON it expects.
7. The expected JSON holds every line: 4 teas at 2 pounds 50, and 1 packet of biscuits at 1 pound 20. Then the total,
   1120 pence. JSONUnit checks every field and every value. Spacing and the order of the fields doesn't matter.
8. Last, the id and the time. In the expected JSON, each is a placeholder that accepts any text. So they only have to
   be there, and a new id or time on each run doesn't break the test.
9. We run both tests against today's total. The loosened test passes. The structured comparison fails, and names the
   field and both values: the total in pence should be 1120, but was 370.
10. Now the total that multiplies price by quantity. We run the same tests. [pause 1s] Both pass, on every run.
