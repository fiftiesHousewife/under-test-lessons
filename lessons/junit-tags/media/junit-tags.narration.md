# Narration: Tags: fast tests first, slow tests apart

One item per scene of [junit-tags.scenes](junit-tags.scenes). The intro and closing slides have their own narration, in
[junit-tags.slides.md](junit-tags.slides.md). Written to be spoken.

1. Step one. JUnit goes in the version catalogue, with its bill of materials, which keeps every JUnit module at one
   version.
2. Step two. Add JUnit Jupiter to the tests, as most builds already do. Tags are part of it, so there is nothing
   more to add.
3. Here are 2 of the 4 quick tests. They give the stock check a warehouse made from a map: 3 car seats on the shelf.
   It lives in memory, so it answers at once.
4. One test asks for 3 and expects a yes. The other asks for 4, and expects a no. Tests like these take a few
   thousandths of a second each.
5. The slow tests start the warehouse's test system before each test, and it takes 2 seconds to start. In real code,
   this is a database, a server, or a whole application starting up.
6. Once it's up, one test asks for the last pushchair on the shelf, and the other for a cot the warehouse doesn't
   stock. Each test waits the 2 seconds first.
7. We run the quick tests with today's build, which has no tags. It runs all 6 tests. The 4 quick ones, and the 2 slow
   warehouse tests too. So every run, after every small change, waits for the warehouse. And when every run is slow,
   people stop running the tests.
8. The way out starts with a tag, in the code. This annotation of our own, called slow, carries JUnit's tag named
   slow, so the name is written once.
9. Put the annotation on the slow test class, and it tags every test in it.
10. In the build file, the quick task now leaves out every test tagged 'slow'. Today's build, which runs every test,
    is still in the file, so you can run both and compare them.
11. A second task runs the same test classes, but only the tests tagged 'slow'.
12. The check task depends on it. So continuous integration, which runs check, still runs every slow test. Nothing
    goes untested.
13. We run the quick task again. [pause 1s] Only the 4 quick tests run, and none of them waits.
14. And now the slow task, as continuous integration would run it. [pause 1s] Only the 2 tests tagged 'slow' run.
