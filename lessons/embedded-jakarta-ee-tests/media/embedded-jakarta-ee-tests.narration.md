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
5. Here is the code under test, today's checkout. It asks the container for a tax rate, without saying which. The
   reduced rate came along, and the checkout never changed.
6. This is a unit test that builds the checkout by hand, and hands it the standard rate itself. So it
   checks the sums, but never gets the rate the server chooses.
7. Next, a test in a container. Weld's JUnit extension starts Weld for each test. The test lists the parts it needs:
   the checkout and both rates. Then it asks Weld for the checkout, wired as the server would wire it, and checks that
   10 euros comes to 12 euros.
8. We run the tests against today's checkout. Built by hand, the checkout is right. In the container, the checkout gets
   the reduced rate, because it's the only one without a mark. So 10 euros comes to 10 euros 50, instead of 12 euros.
9. Now the checkout that asks for the standard rate, by name: its constructor marks the rate it wants as standard. We
   run the same tests. [pause 1s] It's wired as intended.
