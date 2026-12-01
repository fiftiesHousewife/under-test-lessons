// PIT in your own build: copy these blocks into a module's build.gradle.kts. The lesson's own build gets the same
// pitest task from the plugin every lesson applies, so this file is shown, not run.
plugins {
    java
    alias(libs.plugins.pitest) // the Gradle PIT plugin, info.solidsoft.pitest: the pitest task
}

pitest {
    pitestVersion.set(libs.versions.pitest.asProvider())
    junit5PluginVersion.set(libs.versions.pitest.junit5) // PIT's support for JUnit 5 tests
    targetClasses.set(setOf("com.example.shop.*")) // the classes to plant bugs in: your own package
    outputFormats.set(setOf("HTML")) // a report to open in a browser
}
