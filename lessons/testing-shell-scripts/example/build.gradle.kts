plugins {
    alias(libs.plugins.java.conventions)
}

// Testing shell scripts from JUnit: the test runs the script with bash, with stand-in commands put first on its PATH,
// and checks what it leaves behind, what it prints and how it ends. Nothing to add beyond JUnit; on Windows the tests
// use Git for Windows' bash.
//   ./gradlew :lessons:testing-shell-scripts:test -Pcode=today   today's script: a failed upload loses the orders
//   ./gradlew :lessons:testing-shell-scripts:test                the fixed script: the orders are kept until uploaded
// `-Pcode=answer` runs only the exercise's answer (its *AnswerTest) against today's script; -Pcode=today leaves it out.
dependencies {
    testCompileOnly(libs.spotbugs.annotations)
}

val code = providers.gradleProperty("code").getOrElse("fixed")
tasks.test {
    systemProperty("code", code)
    inputs.dir("src/main/scripts")
    when (code) {
        "today" -> filter { excludeTestsMatching("*AnswerTest") }
        "answer" -> filter { includeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}
