# Narration: checks after release

One item per scene of [checks-after-release.scenes](checks-after-release.scenes). The intro and closing slides have
their own narration, in [checks-after-release.slides.md](checks-after-release.slides.md). Written to be spoken.

1. Step one. Add REST Assured, a test library, to the version catalogue. Jackson is there already. The shop uses it
   to read and write JSON.
2. Step two. Jackson is an ordinary dependency, since the shop's own code uses it. REST Assured is a test dependency,
   because only the checks use it.
3. Step three. The build's own tests run in the usual test task. It now leaves out every test class tagged after
   release, so the build never runs the checks against a release.
4. Step four. A task of its own runs only the tagged checks. It passes them the release's address, which we give
   when we run it. Run it as the last step of every release.
5. Here is the tag. It's an annotation of our own, which carries JUnit's tag. A check after release is marked with
   it, and the tasks choose tests by the tag.
6. Now the code under test, today's release. Its settings file names the price list. [pause 600ms] It still names
   prices dot csv. But this release renamed the file to price list dot csv.
7. Here's how the shop reads its price list. It looks for the file the settings name. [pause 600ms] When the file
   isn't there, it writes a warning to the log. Then it carries on with no teas at all.
8. These are the build's tests. They start the shop with settings written in the test, which name the right price
   list. Then they ask for Earl Grey, and expect its name and its price, 6 pounds 50. They pass, whatever the release
   ships.
9. And this is today's only check after release. It asks for the health page, and expects a 200, which means OK, and
   a status of UP. That only says the service started.
10. Each check needs to know where the release is. The release's address comes from the task. With no address, as in
   this lesson, it starts the chosen release here, from the settings file that release shipped with.
11. Every check's requests go to that address. A filter lets through only requests that read. And each request gets
    five seconds to connect, and five to answer, so a release that hangs fails quickly.
12. The filter checks the method of each request. Anything but a read, such as posting an order, is refused before
    it's sent. So the checks can't place an order in production, even by mistake.
13. Now the checks after release. The first asks for Earl Grey, a tea that is always for sale. It expects a 200, and
    a price above zero. Not an exact price, since prices change. The second asks for the list of teas, and
    expects Earl Grey and Assam in it.
14. We run the checks after release against today's release. The health check passes. [pause 600ms] The checks don't.
    Earl Grey answers 404, which means not found. And the list of teas is empty.
15. Here are the settings with this release's names: the right price list, and the free delivery setting. We run the
    same checks against this release. [pause 1s] Every check passes.
