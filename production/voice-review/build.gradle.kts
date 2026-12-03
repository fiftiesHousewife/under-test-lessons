plugins {
    alias(libs.plugins.java.conventions)
}

// The voice review: a page for a person to hear what the lesson voice says and change it by clicking, with no
// phonetic symbols to read or type (README.md). Production only, like deck-voice: it runs the Kokoro voice that
// :production:deck-voice:setUpLessonVoice installs. The review is Java (decision 0036); its one piece of Python,
// voice_helper.py, is the link to the voice library. The tasks:
//   reviewVoice:          runs the review at http://localhost:8765/ until stopped (-PvoiceReviewPort=<port>).
//   buildVoiceReviewSet:  builds the review set of phrases, words and punctuation from review-set.txt, and voices it.
//   testVoiceHelper:      tests voice_helper.py with a stand-in voice (needs python3 only); part of check.

dependencies {
    implementation(project(":lessons:video-tools"))
    implementation(project(":production:deck-voice"))
    implementation(libs.jackson3.databind)
    compileOnly(libs.spotbugs.annotations)
    testCompileOnly(libs.spotbugs.annotations)
}

val repoRoot = rootDir.absolutePath
val port = providers.gradleProperty("voiceReviewPort").orElse("8765")

tasks.register<JavaExec>("reviewVoice") {
    group = "application"
    description = "Runs the voice review at http://localhost:8765/ until stopped (Ctrl+C)."
    dependsOn(":production:deck-voice:setUpLessonVoice")
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.VoiceReview"
    workingDir = rootDir
    environment("KOKORO_MODELS", "$repoRoot/build/voice")
    val root = repoRoot
    val chosen = port
    argumentProviders.add(CommandLineArgumentProvider { listOf(root, chosen.get()) })
}

tasks.register<JavaExec>("buildVoiceReviewSet") {
    group = "application"
    description = "Builds the voice review set from review-set.txt and the decks' narration, and voices new lines."
    dependsOn(":production:deck-voice:setUpLessonVoice")
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.ReviewSet"
    workingDir = rootDir
    environment("KOKORO_MODELS", "$repoRoot/build/voice")
    args(repoRoot)
}

// The review shares the deck tools' package, so it can apply the pronunciation list as they do.
underTest {
    maxClassesPerPackage = 26
}

val testVoiceHelper = tasks.register<Exec>("testVoiceHelper") {
    group = "verification"
    description = "Tests voice_helper.py, the review's link to the voice, with a stand-in voice."
    workingDir = projectDir
    inputs.files(fileTree(projectDir) { include("*.py") })
    outputs.upToDateWhen { false }
    commandLine("python3", "-m", "unittest", "discover", "-s", ".", "-p", "test_*.py")
}

tasks.check {
    dependsOn(testVoiceHelper)
}
