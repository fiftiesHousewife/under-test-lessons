plugins {
    alias(libs.plugins.java.conventions)
}

// Database changes with Liquibase: every change in the changelog applied to real PostgreSQL in a test, before production.
//   ./gradlew :lessons:database-changes-with-liquibase:test -Pcode=today   today's change: PostgreSQL refuses it
//   ./gradlew :lessons:database-changes-with-liquibase:test                the fixed change: both databases take it
dependencies {
    implementation(libs.liquibase.core)
    testImplementation(libs.h2) // H2, the in-memory database the developers use
    testImplementation(libs.postgresql)
    testImplementation(libs.embedded.postgres) // real PostgreSQL, from binaries in jars: no Docker
    testImplementation(enforcedPlatform(libs.embedded.postgres.binaries.bom)) // the PostgreSQL version: 19
    testRuntimeOnly(libs.embedded.postgres.binaries.darwin.arm64v8) // Apple silicon Macs; amd64 comes by default
}

// `-Pcode=answer` runs today's changelog with the exercise's answer (answer/*AnswerTest, the SQL Liquibase would send
// PostgreSQL, written out with no database), which -Pcode=today leaves out.
val code = providers.gradleProperty("code").getOrElse("fixed")
tasks.test {
    systemProperty("code", code)
    if (code == "today") {
        filter { excludeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}
