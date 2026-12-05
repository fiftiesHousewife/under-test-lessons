import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    alias(libs.plugins.java.conventions)
}

// Checks after release: a few read-only checks, tagged after-release, run against a released service by its address.
//   ./gradlew :lessons:checks-after-release:afterReleaseCheck -Pcode=today   today's release: the health check passes,
//                                                                           the shop's checks find no prices
//   ./gradlew :lessons:checks-after-release:afterReleaseCheck                the release with its settings put right
// Against a real release, give its address: -PreleaseUrl=https://shop.example.com. With none, the checks start the
// chosen release on this machine, from its own settings file.
dependencies {
    implementation(libs.jackson3.databind)
    testImplementation(libs.rest.assured)
}

val code = providers.gradleProperty("code").getOrElse("fixed")
val releaseUrl = providers.gradleProperty("releaseUrl").getOrElse("")

// The build's own tests: everything but the checks tagged after-release.
tasks.test {
    useJUnitPlatform {
        excludeTags("after-release")
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}

// The checks after release: only the tests tagged after-release, against the release at releaseUrl.
// -Pcode=today leaves out the exercise's answer; -Pcode=answer runs it against today's release.
val afterReleaseCheck = tasks.register<Test>("afterReleaseCheck") {
    description = "Runs the read-only checks tagged after-release against a released service."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("after-release")
    }
    systemProperty("code", code)
    systemProperty("releaseUrl", releaseUrl)
    if (code == "today") {
        filter { excludeTestsMatching("*.answer.*") }
    }
    // After every project's tests, not beside them: a check's answer is timed, and a busy build could slow it.
    mustRunAfter(rootProject.subprojects.map { other -> other.tasks.withType<Test>().matching { it.name == "test" } })
    outputs.upToDateWhen { false }
    testLogging {
        quiet {
            events("passed", "failed")
            exceptionFormat = TestExceptionFormat.FULL
            showStackTraces = false
        }
    }
    ignoreFailures = true // every check runs and prints; afterReleaseSummary then fails the build if one failed
    finalizedBy("afterReleaseSummary")
}

// After the checks, one line: every check passed, or the build fails, saying how many didn't.
tasks.register("afterReleaseSummary") {
    description = "Says whether every check after release passed, and fails the build if one didn't."
    group = "verification"
    val results = layout.buildDirectory.dir("test-results/afterReleaseCheck")
    doLast {
        val reports = results.get().asFile.listFiles { file -> file.name.endsWith(".xml") }.orEmpty()
        fun count(attribute: String) = reports.sumOf { report ->
            Regex("$attribute=\"(\\d+)\"").find(report.readText())?.groupValues?.get(1)?.toInt() ?: 0
        }
        val ran = count("tests")
        val failed = count("failures") + count("errors")
        if (failed > 0) {
            throw GradleException("$failed of $ran checks after release failed")
        }
        logger.quiet("All $ran checks after release passed.")
    }
}
tasks.check {
    dependsOn(afterReleaseCheck)
}

// Coverage counts what the checks after release run, as well as the build's own tests.
val coverageOfBoth = fileTree(layout.buildDirectory.dir("jacoco")) { include("test.exec", "afterReleaseCheck.exec") }
tasks.jacocoTestCoverageVerification {
    executionData.setFrom(coverageOfBoth)
    dependsOn(afterReleaseCheck)
}
tasks.jacocoTestReport {
    executionData.setFrom(coverageOfBoth)
    dependsOn(afterReleaseCheck)
}

// Each lesson's code reads on its own, so this one keeps its own copy of the small helper that answers in JSON, which
// other lessons have too: it is left out of the copy-paste check across projects, and still checked within itself.
underTest {
    copiesAcrossProjects = false
}
