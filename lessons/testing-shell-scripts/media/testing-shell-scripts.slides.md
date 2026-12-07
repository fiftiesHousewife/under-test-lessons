# Slides: testing shell scripts

Sources: the Bash reference manual, gnu.org/software/bash/manual (a command without a slash is looked for in each
folder PATH names, in order; set -e ends the script when a command fails, -u treats an unset variable as an error,
pipefail gives a pipeline the exit code of the last command in it that failed); curl's manual, curl.se/docs/manpage.html
(--upload-file sends a file with PUT; --fail makes an HTTP error end in exit code 22; exit code 7 means it couldn't
connect); the JDK's ProcessBuilder documentation (environment() is a copy of the process's environment for the
programs it starts; directory() sets the folder they start in); JUnit's user guide, docs.junit.org (@TempDir gives each
test a new folder, deleted after it); Gerard Meszaros, xUnit Test Patterns (2007), xunitpatterns.com (test double, the
general name for a stand-in); github.com/bats-core/bats-core (Bats, a test framework for bash, first written by Sam
Stephenson, kept by the bats-core organisation since 2017); github.com/jasonkarns/bats-mock (stand-in commands for Bats,
put on PATH); shellcheck.net; Git for Windows, gitforwindows.org (it installs bash, the Git Bash); the lesson's own runs.

## intro: Testing shell scripts
- The problem: a nightly script that is never tested
- The fix: run it from a JUnit test
- The trick: stand-in commands, first on its PATH
Picture: terminal
Say: In this lesson, we look at testing shell scripts from JUnit, with stand-in commands. We'll see a nightly script
  whose only test can't fail, and a script that loses a day's orders when the network is down. Then a JUnit test runs
  the same script, with small stand-in programs in place of the real ones, and makes the upload fail on purpose.
  [pause 1s]

## intro: Our example: the nightly orders archive
- A bash script runs every night, with the day's orders file
- It compresses the file, and uploads it to the archive with curl
- Then it deletes the local copies
- It ends with exit code 0 when all went well
Picture: files
Say: Our example is a shop's nightly archive. A bash script runs every night, with the day's orders file. It
  compresses the file, and uploads it to the archive with curl, a program that sends and fetches web addresses. Then it
  deletes the local copies, to keep the disk free. Like every program, it ends with an exit code. 0 means all went
  well, and the scheduler that runs it reads that code.

## intro: When the upload fails
- One night, the archive can't be reached
- curl fails, and the script carries on
- It deletes the orders, and ends with 0
- The day's orders are gone, and the scheduler raises no alarm
Picture: bug
Say: So what happens on a bad night? [pause 1600ms] One night, the archive can't be reached. curl fails, with its
  own exit code, and the script carries straight on. It deletes the orders file, and ends with 0, all well. The day's
  orders are gone, and the scheduler has no reason to tell anyone. The script was never tested, because it calls curl,
  and curl reaches a real server.

## intro: Stand-in commands
- A script finds each program by name, in the folders its PATH lists
- Put a folder of stand-ins first, and the script runs those
- Each stand-in notes how it was called, and answers as the test says
Picture: plug
Say: The fix is a stand-in command. A script finds each program by name, by looking in the folders its path lists, in
  order. The path is a setting every program is given. So a test can put a folder of small stand-in programs first. The
  script calls curl, and gets the stand-in. Each stand-in notes how it was called, and answers as the test says: it
  works, or it fails, with the exit code the real curl would give. A stand-in like this is a kind of test double.

## intro: Run from JUnit
- JUnit gives each test its own folders
- Java's ProcessBuilder runs bash, with the stand-ins first on the PATH
- The test checks the files left, what was printed, and the exit code
- On Windows, the bash that Git for Windows installs
Picture: switch
Say: The test is an ordinary JUnit test. JUnit gives it new folders, one for the orders and one for the stand-ins.
  Java's process builder runs the script with bash, with the stand-ins first on its path. Then the test checks what a
  person would: the files left behind, what the script printed, and the exit code. It needs nothing beyond JUnit. On
  Windows, the test runs the bash that Git for Windows installs.

Include: how-we-build

## closing: When to test a script this way
- Before changing a script that calls other programs: curl, scp, a database's tool
- Make each stand-in fail as the real program does, and test what happens next
- Call programs by name, never by a fixed path, so a stand-in can take their place
- Now and then, check the real program still answers that way
Picture: map
Say: When should you test a script this way? [pause 1600ms] Before you change a script that calls other programs:
  curl, copying files to another machine, a database's command-line tool. Make each stand-in fail as the real program
  does, and test what the script does next. Scripts must call programs by name, not by a fixed folder, or no stand-in
  can take their place. And a stand-in answers only as you think the real program does, so now and then, check the
  real program still answers that way.

## closing: Where the idea came from
- Test doubles: Gerard Meszaros named them, in xUnit Test Patterns, 2007
- Bats, a test framework for bash, with bats-mock's stand-ins on the PATH
- ShellCheck finds common mistakes in a script before it runs
Picture: book
Say: Stand-ins in tests have a general name, test doubles, from Gerard Meszaros's book, x unit Test Patterns, in 2007.
  Shell scripters use the same trick: Bats is a test framework written for bash, and bats-mock puts stand-in commands on
  the path, as this lesson does from JUnit. And ShellCheck finds common mistakes in a script before it ever runs.

## closing: Find out more
- https://www.gnu.org/software/bash/manual/bash.html — the Bash manual: how commands are found, and set -e
- https://curl.se/docs/manpage.html — curl's manual, and its exit codes
- https://www.shellcheck.net — ShellCheck
- {lessons-repo}/tree/main/lessons/testing-shell-scripts — run this lesson yourself: its scripts and tests
- Exercise: a stand-in date, to check the archive's name; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the Bash manual, on how commands are found and how a script stops on a failure. The
  links on screen also give curl's exit codes, ShellCheck, and this lesson's scripts and tests, to run yourself. And
  try the exercise in the README: a stand-in for the date command, to check the name the archive is given.
