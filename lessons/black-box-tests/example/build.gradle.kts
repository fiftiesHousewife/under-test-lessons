plugins {
    alias(libs.plugins.java.conventions)
}

// Black-box tests of a whole application: start it as it ships, and test it only through what it receives and sends.
//   ./gradlew :lessons:black-box-tests:test -Pcode=today   today's order service: the black-box test finds the lost order
//   ./gradlew :lessons:black-box-tests:test                the fixed order service: every test passes
dependencies {
    implementation(libs.jackson3.databind)
    implementation(libs.postgresql)
    testImplementation(libs.embedded.postgres) // real PostgreSQL, from binaries in jars: no Docker
    testImplementation(enforcedPlatform(libs.embedded.postgres.binaries.bom)) // the PostgreSQL version: 19
    testRuntimeOnly(libs.embedded.postgres.binaries.darwin.arm64v8) // Apple silicon Macs; amd64 comes by default
    testImplementation(libs.rest.assured)
    testImplementation(libs.wiremock)
}

// `./gradlew :lessons:black-box-tests:test -Pcode=answer` runs today's order service with the exercise's answer
// (answer/*AnswerTest), which -Pcode=today leaves out.
val code = providers.gradleProperty("code").getOrElse("fixed")
tasks.test {
    systemProperty("code", code)
    if (code == "today") {
        filter { excludeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}

// Today's order service is the "before", run with -Pcode=today; coverage is measured on the rest.
tasks.jacocoTestCoverageVerification {
    val fixedCode = sourceSets.main.get().output.classesDirs.asFileTree.matching { exclude("**/today/**") }
    classDirectories.setFrom(fixedCode)
}

// Each lesson's code reads on its own, so this one keeps its own copy of the small helper that answers in JSON, which
// other lessons have too: it is left out of the copy-paste check across projects, and still checked within itself.
underTest {
    copiesAcrossProjects = false
}
