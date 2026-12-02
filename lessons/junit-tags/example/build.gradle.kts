import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    alias(libs.plugins.java.conventions)
}

// Tags: fast tests first, slow tests apart. JUnit's @Tag comes with the build conventions' JUnit, so there is nothing
// to add; the build gives each kind of test its own task.
//   ./gradlew :lessons:junit-tags:test -Pcode=today   today's build: no tags, so the quick task runs the slow tests too
//   ./gradlew :lessons:junit-tags:test                the quick task leaves out the tests tagged slow
//   ./gradlew :lessons:junit-tags:slowTest            only the tests tagged slow; check runs them, so CI does
val todaysBuild = providers.gradleProperty("code").getOrElse("fixed") == "today"

// The quick task, for every change.
tasks.test {
    useJUnitPlatform {
        if (!todaysBuild) {
            excludeTags("slow")
        }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching builds never shows a stale result
}

// The slow task, for CI: the same test classes, only those tagged slow.
val slowTest = tasks.register<Test>("slowTest") {
    description = "Runs only the tests tagged slow."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("slow")
    }
    shouldRunAfter(tasks.test)
    outputs.upToDateWhen { false }
}
tasks.check {
    dependsOn(slowTest)
}

// The slow task prints each test, and a one-line summary, as the quick task does.
slowTest.configure {
    testLogging {
        quiet {
            events("passed", "failed")
            exceptionFormat = TestExceptionFormat.FULL
            showStackTraces = false
        }
    }
    addTestListener(object : TestListener {
        override fun beforeSuite(suite: TestDescriptor) {}
        override fun beforeTest(testDescriptor: TestDescriptor) {}
        override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {}
        override fun afterSuite(suite: TestDescriptor, result: TestResult) {
            if (suite.parent == null) {
                logger.quiet("${result.testCount} tests tagged slow ran, ${result.failedTestCount} failed.")
            }
        }
    })
}

// The exercise's answer (the answer package): `./gradlew :lessons:junit-tags:test -Pcode=answer` keeps the tagged
// build and adds the answer, so the quick task runs its quick test and leaves out the one tagged slow. The three runs
// above leave the answer out, so they show what they always did; check runs it with a task of its own.
val answerRun = providers.gradleProperty("code").getOrElse("fixed") == "answer"
if (!answerRun) {
    tasks.test { filter { excludeTestsMatching("*.answer.*") } }
    slowTest.configure { filter { excludeTestsMatching("*.answer.*") } }
}
val answerTest = tasks.register<Test>("answerTest") {
    description = "Runs the exercise's answer, quick and slow tests alike."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform()
    filter { includeTestsMatching("*.answer.*") }
    shouldRunAfter(slowTest)
}
tasks.check {
    dependsOn(answerTest)
}
