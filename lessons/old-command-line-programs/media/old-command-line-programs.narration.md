# Narration: old command-line programs

One item per scene of [old-command-line-programs.scenes](old-command-line-programs.scenes). The intro and closing slides
have their own narration, in [old-command-line-programs.slides.md](old-command-line-programs.slides.md). Written to be
spoken.

1. Step one. Add System Stubs to the version catalogue, with SpotBugs' annotations.
2. Step two. Add it as a test dependency of the lesson. System Stubs' own classes carry SpotBugs annotations, so the
   build needs those too, only to compile.
3. Step three. System Stubs changes the environment variables with a Java agent, from a library called Byte
   Buddy. The build gives that agent to the test process when it starts, so the process never has to attach it to
   itself.
4. Here is the code under test, today's program, all in one main method. Its first line reads the limit straight
   from the environment. The next two read every payment straight from standard input. A test can only change those by
   changing the system itself.
5. Inside the loop, each payment is checked against the limit. At the first one over it, the program prints the
   account, then calls Java's exit, which ends the whole process. [pause 1s] That's the code the nightly script relies
   on, and it's the code a test can't reach. Anything that runs this program ends when it does.
6. Next come the weak tests, all 3 of them. They test the pieces. The first reads one line, an account and an
   amount, and checks it becomes the right payment.
7. The second checks a payment against the limit: exactly the limit is allowed, one paisa more is over. The third
   refuses a line without an amount. None of them runs the program. So they never check its environment variable, its
   input, what it prints, or how it ends.
8. Now the strong test. It runs the whole program, with System Stubs' stubs in place of what it takes from the system.
   Each stub is a field marked with System Stubs' annotation. One sets the environment variable to 50000 paise, one
   gives the program its standard input, and one catches what it prints.
9. The exit code needs something else. The last field holds it, minus 1 until the program ends. The test passes the
   program its own exit, which only records the number.
10. Let's take one test. It lowers the limit to 2000 paise, and gives the program three payments. The second one, 2500
    paise, is over the limit. Then it runs the program, with the stubbed output and the exit that records.
11. Its checks follow. The program must print the first payment as accepted, then the second as over the limit, and
    nothing after. And the exit code must be 1, the number the nightly script reads to call a person.
12. We run the tests against today's program. [pause 1s] The first test passes: System Stubs runs today's code
    unchanged. Then today's program calls Java's exit, and that stops the whole test run. The other tests never run
    at all.
13. Next, the program after one small change. Its constructor takes two things: how to print, and how to end. Java's
    own printing and exit can go in, or, in a test, ones that only record.
14. It still reads its environment variable and standard input, as before. And it ends in one place, on the
    highlighted line, by handing a code to the exit it was given: 0 when every payment was accepted, 1 when one
    wasn't.
15. Over the limit, the loop prints the account through the print it was given, and returns 1. It never calls Java's
    exit itself. Whatever runs the program chooses how it ends.
16. Then we run the same tests. [pause 1s] Every test passes, and nothing stops the test run.
