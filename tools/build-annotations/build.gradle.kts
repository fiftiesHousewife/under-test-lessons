plugins {
    alias(libs.plugins.java.conventions)
}

// Says why a failed build failed, on the workflow run's page and through GitHub's API, without the log being
// downloaded: each "What went wrong" section of a Gradle log, each problem the lesson checks name, and each failed test
// in the test results, printed as a GitHub annotation. The Build workflow runs it after a failed check, on Linux and
// Windows. It needs nothing but the JDK, and nothing check rebuilds, so a broken lesson or tool can't stop it.
//   annotateFailedBuild -Plog=<Gradle log> [-Ptests=<folder to search for test results>], both relative to the
//   repository.
dependencies {
    compileOnly(libs.spotbugs.annotations)
    testCompileOnly(libs.spotbugs.annotations)
}

val repoRoot = rootDir

tasks.register<JavaExec>("annotateFailedBuild") {
    group = "verification"
    description = "Prints a failed build's reasons as GitHub annotations (-Plog=<Gradle log>, -Ptests=<folder>)."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.annotations.BuildFailureAnnotations"
    workingDir = repoRoot
    val root = repoRoot
    val log = providers.gradleProperty("log")
    val tests = providers.gradleProperty("tests")
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(root.resolve(log.get()).absolutePath) +
            listOfNotNull(tests.orNull?.let { root.resolve(it).absolutePath })
    })
}
