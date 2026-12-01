// PIT and JaCoCo in your own build, set up as this lesson uses them: copy these blocks into a module's
// build.gradle.kts, beside the list of changed classes the lesson's build file works out from git. The lesson's own
// build gets the same tasks from the plugin every lesson applies, so this file is shown, not run.
plugins {
    java
    jacoco // Gradle's own JaCoCo plugin: the coverage report and the coverage gate
    alias(libs.plugins.pitest) // the Gradle PIT plugin, info.solidsoft.pitest: the pitest task
}

pitest {
    pitestVersion.set(libs.versions.pitest.asProvider())
    junit5PluginVersion.set(libs.versions.pitest.junit5) // PIT's support for JUnit 5 tests
    targetClasses.set(changedClasses.map { "*.$it" }) // plant bugs only in the changed classes
    outputFormats.set(setOf("HTML", "XML")) // the XML report is what the gate after PIT reads
}
