pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // Where Gradle downloads a JDK 25 if none is installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "under-test-lessons"

// Each lessons/<id>/example becomes the project :lessons:<id>.
rootDir.resolve("lessons").listFiles()?.sorted()?.forEach { dir ->
    if (dir.resolve("example/build.gradle.kts").isFile) {
        include(":lessons:${dir.name}")
        project(":lessons:${dir.name}").projectDir = dir.resolve("example")
    }
}
// Tools for lesson decks: the checks of what decks are built from, slide pictures, decks and recording scripts.
include(":lessons:video-tools")
project(":lessons:video-tools").projectDir = rootDir.resolve("lessons/_shared/video-tools")
// The deck's voice and its review run outside a company only; a copy without production/ still builds.
if (rootDir.resolve("production/deck-voice").isDirectory) {
    include(":production:deck-voice")
    project(":production:deck-voice").projectDir = rootDir.resolve("production/deck-voice")
    include(":production:voice-review")
    project(":production:voice-review").projectDir = rootDir.resolve("production/voice-review")
}
// Checks that lesson.yaml files, the catalogue, the lessons index and the toolkit's techniques agree.
include(":tools:lesson-checks")
// Says why a failed build failed, as GitHub annotations; CI runs it after a failed check.
include(":tools:build-annotations")
