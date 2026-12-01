plugins {
    alias(libs.plugins.java.conventions)
}

// Real databases in tests: the same query tested on an in-memory database, and on real PostgreSQL started by the test.
//   ./gradlew :lessons:real-databases-in-tests:test -Pcode=today   today's query: H2 passes, PostgreSQL fails
//   ./gradlew :lessons:real-databases-in-tests:test                the fixed query: both databases agree
dependencies {
    testImplementation(libs.h2) // H2, a database held in memory
    testImplementation(libs.postgresql)
    testImplementation(libs.embedded.postgres) // real PostgreSQL, from binaries in jars: no Docker
    testImplementation(enforcedPlatform(libs.embedded.postgres.binaries.bom)) // the PostgreSQL version: 19
    testRuntimeOnly(libs.embedded.postgres.binaries.darwin.arm64v8) // Apple silicon Macs; amd64 comes by default
}

// `-Pcode=answer` runs today's query with the exercise's answer (answer/*AnswerTest, on H2 told to sort nulls as
// PostgreSQL does), which -Pcode=today leaves out.
val code = providers.gradleProperty("code").getOrElse("fixed")
tasks.test {
    systemProperty("code", code)
    if (code == "today") {
        filter { excludeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}
