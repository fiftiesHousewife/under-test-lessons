plugins {
    alias(libs.plugins.java.conventions)
}

// Generated test data: each test states only the fields it is about, and Instancio fills in every other field,
// differently on each run, so an assumption hidden in hand-built data shows up as a failure with its seed.
//   ./gradlew :lessons:generated-test-data:test -Pcode=today   today's dispatch: hand-built pass, Instancio's fail
//   ./gradlew :lessons:generated-test-data:test                the fixed dispatch: every test passes
// The switch chooses the main code: today's dispatch (-Pcode=today or -Pcode=answer) or the fix (the default). It also
// chooses the tests: -Pcode=today runs the lesson's tests without the exercise's answer, -Pcode=answer runs only the
// answer (answer/*AnswerTest), and the default runs them all.
dependencies {
    testImplementation(libs.instancio.junit)
}

val code = providers.gradleProperty("code").getOrElse("fixed")
tasks.test {
    systemProperty("code", code)
    filter {
        when (code) {
            "today" -> excludeTestsMatching("*AnswerTest")
            "answer" -> includeTestsMatching("*AnswerTest")
        }
    }
    testLogging.quiet.showStandardStreams = true // Instancio's list of failed tests and their seeds
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}

// Today's dispatch is the "before", run with -Pcode=today; coverage is measured on the rest.
tasks.jacocoTestCoverageVerification {
    val fixedCode = sourceSets.main.get().output.classesDirs.asFileTree.matching { exclude("**/today/**") }
    classDirectories.setFrom(fixedCode)
}
