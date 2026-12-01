# Narration: embedded Jakarta EE tests

One item per scene of [embedded-jakarta-ee-tests.scenes](embedded-jakarta-ee-tests.scenes). The intro and closing slides
have their own narration, in [embedded-jakarta-ee-tests.slides.md](embedded-jakarta-ee-tests.slides.md). Written to be
spoken.

1. Step one. Add Weld's JUnit support to the version catalogue, with the programming interface for CDI. A third entry,
   Weld's bill of materials, lifts Weld itself to the version that matches that interface.
2. Step two. The lesson compiles against the CDI interface, which the application server provides in production. Its
   tests use Weld, at the version the bill of materials sets.
3. First, the mark itself. It's a CDI qualifier: an annotation that lets code ask for a bean by name. The mark is kept
   while the code runs, so the container can read it.
4. The standard rate carries the mark, and gives 20%. The reduced rate gives 5%, and has no mark at all.
5. Here is the code under test, today's checkout. Its constructor takes a tax rate, and the container supplies it.
   The highlighted lines ask for any tax rate, without saying which. [pause 1s] That was fine while there was only one
   rate. Then the reduced rate came along, and the checkout never changed.
6. The total is one line. It adds tax to the net amount, at whatever rate the checkout was given. So the sum itself is
   right. What's missing is the choice of rate, back in the constructor.
7. This is a unit test that builds the checkout by hand, and hands it the standard rate itself. So it
   checks the sums, but never gets the rate the server chooses. That's why the missing choice went unnoticed.
8. Next, a test in a container. Weld's JUnit extension starts Weld for each test. The highlighted setup lists the parts
   the test needs: the checkout and both rates. Weld reads their marks, just as the server would.
9. The test then asks Weld for the checkout, wired as the server would wire it. It doesn't pick a rate itself. It
   checks that 10 euros comes to 12 euros.
10. We run the tests against today's checkout. Built by hand, the checkout is right. In the container, the checkout gets
    the reduced rate, because it's the only one without a mark. So 10 euros comes to 10 euros 50, instead of 12 euros.
11. Now the checkout that asks for the standard rate, by name: its constructor marks the rate it wants as standard. We
    run the same tests. [pause 1s] It's wired as intended.
