// JUnit in your own build: copy these blocks into a module's build.gradle.kts. The lessons' own builds get the same
// from the plugin every lesson applies, so this file is shown, not run.
plugins {
    java
}

dependencies {
    testImplementation(platform(libs.junit.bom)) // every JUnit module at the one version in the catalogue
    testImplementation(libs.junit.jupiter) // JUnit Jupiter: its API, parameterised tests, and the engine that runs them
    testRuntimeOnly(libs.junit.platform.launcher) // what Gradle starts the tests with
}

tasks.test {
    useJUnitPlatform() // run the tests on the JUnit Platform
}
