plugins {
    alias(libs.plugins.java.conventions)
}

// Parameterised tests: one test, many cases, each reported on its own. JUnit's parameterised tests come with the
// build conventions' JUnit, so there is nothing to add.
//   ./gradlew :lessons:parameterised-tests:test -Pcode=today   the calculator in use today: the table finds a bug
//   ./gradlew :lessons:parameterised-tests:test                the nearest-penny calculator: every case passes
// `-Pcode=answer` runs the calculator in use today with the exercise's answer (answer/*AnswerTest), which -Pcode=today
// leaves out.
val code = providers.gradleProperty("code").getOrElse("fixed")
tasks.test {
    systemProperty("code", code)
    if (code == "today") {
        filter { excludeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching calculators never shows a stale result
}
