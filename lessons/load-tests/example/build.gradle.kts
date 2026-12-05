plugins {
    alias(libs.plugins.java.conventions)
    alias(libs.plugins.gatling)
}

// Load tests: Gatling sends an old price service the requests of 30 shoppers at once, and an agreed limit on its
// response times fails the build when the service is too slow under load.
//   ./gradlew :lessons:load-tests:test -Pcode=today       today's service: the ordinary tests pass, one request at a time
//   ./gradlew :lessons:load-tests:loadTest -Pcode=today   today's service under load: the agreed limit fails the build
//   ./gradlew :lessons:load-tests:loadTest                the fixed service under the same load: within the limit
// The Gatling plugin adds the gatling source set (src/gatling/java), where simulations live, and Gatling itself.

// `-Pcode=answer` runs today's service with the exercise's answer: the same simulation, with a second limit.
val code = providers.gradleProperty("code").getOrElse("fixed")

tasks.test {
    systemProperty("code", code)
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}

// The plugin's own gatlingRun task runs Gatling on the Java that runs Gradle, which may be older than the Java 25 the
// lesson is built for. These tasks run a simulation the same way, on the lesson's own Java, as the tests run, and end
// in one line, not a stack of process details, when a limit is broken.
fun JavaExec.gatling(simulation: String, service: String) {
    group = "verification"
    classpath = configurations["gatlingRuntimeClasspath"]
    mainClass = "io.gatling.app.Gatling"
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    // The plugin's own settings for Gatling's JVM, such as the packages it may open. Netty, which sends Gatling's
    // requests, loads a native library; the last setting keeps the JVM's warning about it off screen.
    jvmArgs(gatling.jvmArgs + "--enable-native-access=ALL-UNNAMED")
    systemProperty("code", service)
    val simulationClass = "io.github.fiftieshousewife.undertest.techniques.load.$simulation"
    val reports = layout.buildDirectory.dir("reports/gatling")
    argumentProviders.add(CommandLineArgumentProvider {
        listOf("-s", simulationClass, "-rf", reports.get().asFile.path)
    })
    isIgnoreExitValue = true
    doLast {
        // Gatling ends with 2 when the run broke a limit, and with another number when it couldn't run.
        when (executionResult.get().exitValue) {
            0 -> Unit
            2 -> throw GradleException("The load test broke an agreed limit.")
            else -> throw GradleException("The load test couldn't run.")
        }
    }
    outputs.upToDateWhen { false }
}

tasks.register<JavaExec>("loadTest") {
    description = "Runs the Gatling load test of the price service (-Pcode=today for today's service)."
    gatling(if (code == "answer") "answer.PriceAnswerSimulation" else "PriceSimulation", code)
}

// check runs the exercise's answer, which holds the service to both limits, on the fixed service: about 20 seconds,
// well within both limits, so a change that breaks the simulations or slows the fix fails the build.
val loadTestOfTheFix = tasks.register<JavaExec>("loadTestOfTheFix") {
    description = "Runs the exercise's load test, with both limits, on the fixed price service."
    gatling("answer.PriceAnswerSimulation", "fixed")
}
tasks.check {
    dependsOn(loadTestOfTheFix)
}

// Today's handler is the "before", run with -Pcode=today; coverage is measured on the rest.
tasks.jacocoTestCoverageVerification {
    val fixedCode = sourceSets.main.get().output.classesDirs.asFileTree.matching { exclude("**/today/**") }
    classDirectories.setFrom(fixedCode)
}

// Each lesson's code reads on its own, so this one keeps its own copy of the small helper that answers in JSON, which
// other lessons have too: it is left out of the copy-paste check across projects, and still checked within itself.
underTest {
    copiesAcrossProjects = false
}
