# Narration: testing shell scripts

One item per scene of [testing-shell-scripts.scenes](testing-shell-scripts.scenes). The intro and closing slides have
their own narration, in [testing-shell-scripts.slides.md](testing-shell-scripts.slides.md). Written to be spoken.

1. Here is the script under test, today's nightly archive. It takes two arguments: the orders file, and the
   archive's address. [pause 600ms] It works out the archive's name from the date. [pause 600ms] It compresses the
   orders into that file. Then it calls curl, to upload the file to the archive.
2. Next, it deletes both files, the orders and the compressed copy. And it prints that it archived them. [pause 1s]
   Look at what's missing. Nothing asks whether curl worked. A bash script carries on after a command fails, unless it
   is told not to. So this script deletes the orders either way, and ends with 0.
3. Now the stand-ins. A stand-in command is a small bash script, which the test writes into its own folder, under the
   real program's name: curl. Its first line notes the arguments it was called with, in a file beside it, so the test
   can read them later. Then it runs whatever lines the test gives it.
4. Two kinds cover most tests. A working stand-in just ends with 0, as a program that succeeded does. A failing one
   writes the test's message to its error output, as the real program would, then ends with the exit code the test
   chose.
5. The runner starts the script. Java's process builder runs bash, with the script and its arguments, in the test's
   folder. The lines that matter put the stand-ins' folder first on the path. When the script calls curl, bash looks
   there first, and finds the stand-in. Windows spells the path's name in its own way, so the runner uses the name
   it finds, and adds the tools that come with Git, at the end.
6. When the script ends, the runner keeps three things: what it printed, what it wrote to its error output, and its
   exit code. Those are what a scheduler, or a person, would read the next morning.
7. Now, [pause 300ms] the weak test. It writes the day's orders into its folder, and makes a stand-in curl that always
   works. Then it runs the script, with the orders file and the archive's address.
8. It checks two things. The script ended with 0, and it called curl once, to upload. Both are true of today's script.
   The weak test never asks what happens when the upload fails, which is the night that loses the orders.
9. The strong test asks exactly that. Its stand-in curl fails as the real one does when it can't reach the server: it
   says it failed to connect, and ends with exit code 7, curl's own code for that.
10. Then it checks three things. The orders file must still be there. The script must end in an error, so the
    scheduler raises the alarm. And it must say what went wrong. [pause 600ms] A strong test fails when the code is
    wrong. A weak test passes anyway.
11. Let's run all the tests against today's script. The weak test passes. The strong test fails, three ways at once:
    the orders file is gone, the script ended with 0, and it said nothing about the upload. Only curl's own complaint
    was printed.
12. Here is the fixed script. The upload is now inside an if. When curl fails, the script says the upload failed, and
    which files it kept, on its error output, and ends with 1. Only after a good upload does it delete the files. And
    curl is given fail, so a refusal from the archive counts as a failure too.
13. Its first line does more. Set minus e makes the script stop at any command that fails, with an error, instead of
    carrying on. Minus u treats a missing variable as an error, and pipe fail does the same for a pipeline. Together,
    they stop the next mistake of this kind.
14. And the same tests, against the fixed script. The stand-ins, the runner and the checks are unchanged. [pause 600ms]
    Every test passes. The orders are kept when the upload fails, and the scheduler hears about it.
