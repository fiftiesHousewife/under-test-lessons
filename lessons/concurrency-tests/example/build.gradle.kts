plugins {
    alias(libs.plugins.java.conventions)
}

// Concurrency tests: Lincheck calls an old box office from several threads in many orders, and finds the order in
// which two customers both get the last seat.
//   ./gradlew :lessons:concurrency-tests:test -Pcode=today   today's box office: Lincheck prints the failing order
//   ./gradlew :lessons:concurrency-tests:test                the fixed box office: every order gives a possible result
dependencies {
    testImplementation(libs.lincheck)
}

// `./gradlew :lessons:concurrency-tests:test -Pcode=answer` runs today's box office with the exercise's answer
// (answer/*AnswerTest), which -Pcode=today leaves out.
val code = providers.gradleProperty("code").getOrElse("fixed")

// Lincheck rewrites the classes under test as they load, so it can switch threads between their steps, through an
// agent it puts into the running test process with Byte Buddy. Attaching to a running process needs an attach socket,
// which locked-down machines and sandboxes refuse ("Could not self-attach to current VM"), so the tests start with
// the agent already in place instead: Byte Buddy's own agent jar, which names its start-up class in its manifest.
// Byte Buddy then finds its agent installed, and attaches nothing.
val byteBuddyAgentJar = configurations.testRuntimeClasspath.map { classpath ->
    classpath.filter { it.name.matches(Regex("byte-buddy-agent-\\d.*\\.jar")) }.singleFile
}

tasks.test {
    val agentJar = byteBuddyAgentJar
    jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-javaagent:" + agentJar.get().absolutePath) })
    // Lincheck joins the boot class path, which turns the JVM's class sharing off, and uses sun.misc.Unsafe; these
    // keep the JVM's warnings about both off screen.
    jvmArgs("-Xshare:off", "--sun-misc-unsafe-memory-access=allow")
    systemProperty("code", code)
    if (code == "today") {
        filter { excludeTestsMatching("*AnswerTest") }
    }
    outputs.upToDateWhen { false } // a lesson always reruns its tests, so switching versions never shows a stale result
}

// Today's box office is the "before", run with -Pcode=today; coverage is measured on the rest.
tasks.jacocoTestCoverageVerification {
    val fixedCode = sourceSets.main.get().output.classesDirs.asFileTree.matching { exclude("**/today/**") }
    classDirectories.setFrom(fixedCode)
}
