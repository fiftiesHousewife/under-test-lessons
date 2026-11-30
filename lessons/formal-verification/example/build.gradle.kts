plugins {
    alias(libs.plugins.java.conventions)
}

// Formal verification: KeY proves an old binary search against its contract, written in JML, for every input, from a
// JUnit test. With KeY's default rules, where an int never overflows, today's code is "proved"; with Java's own
// integer rules, the proof of today's midpoint stays open, and the fix is proved.
//   ./gradlew :lessons:formal-verification:test -Pcode=today --tests DefaultRulesProofTest   KeY's defaults: "proved"
//   ./gradlew :lessons:formal-verification:test -Pcode=today --tests JavaRulesProofTest      Java's rules: still open
//   ./gradlew :lessons:formal-verification:test -Pcode=today --tests MidpointTest            the overflow, in a test
//   ./gradlew :lessons:formal-verification:test                                              the fix: proved
// JavaSMT, with the solvers Princess and Ostrich, serves the exercise only.
dependencies {
    // KeY is under GPL-2.0, so it stays a test dependency and is never shipped. Gradle reads KeY's module metadata,
    // where JUnit, AssertJ, Logback and Jackson belong only to its test fixtures, so nothing needs excluding here. Its
    // POMs, which Maven reads, list them as compile dependencies of key.util: a Maven build excludes them.
    testImplementation(libs.key.core)
    testImplementation(libs.java.smt)
    testRuntimeOnly(libs.princess)
    testRuntimeOnly(libs.ostrich)
}

// `./gradlew :lessons:formal-verification:test -Pcode=answer` runs the exercise's answer (answer/*AnswerTest) alone,
// on today's code; -Pcode=today leaves it out.
val code = providers.gradleProperty("code").getOrElse("fixed")

tasks.test {
    systemProperty("code", code)
    // KeY reads the code to prove from its source, not its classes.
    systemProperty("sources", file("src/main/java").absolutePath)
    // KeY keeps its settings in a folder of its own, by default in the home folder. Its key.home setting moves the
    // folder into the build directory, so a run changes nothing outside the lesson.
    systemProperty("key.home", layout.buildDirectory.dir("key").get().asFile.absolutePath)
    when (code) {
        "today" -> filter { excludeTestsMatching("*AnswerTest") }
        "answer" -> filter { includeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}

// Today's binary search is the "before", run with -Pcode=today; coverage is measured on the rest.
tasks.jacocoTestCoverageVerification {
    val fixedCode = sourceSets.main.get().output.classesDirs.asFileTree.matching { exclude("**/today/**") }
    classDirectories.setFrom(fixedCode)
}
