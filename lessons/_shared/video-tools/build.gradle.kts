plugins {
    alias(libs.plugins.java.conventions)
}

// The deck tools that run anywhere the lessons do, inside a company included: the checks of lesson scene files,
// slides and narration, slide pictures and decks. The tool that reads narration aloud is in production/deck-voice,
// which only the machine that voices the decks runs. The main tasks:
//   checkLessonDecks:   catches mistakes in what decks are built from: scene and narration counts, code panels that
//                       would show the wrong file or lines, live runs without kept output or that don't fit one
//                       screen, slides without sources or repository links, and slides without a voice clip.
//   buildLessonDecks:   rebuilds every deck from its scene file, slides, narration and kept outputs, branded with a
//                       company's folder where lessonBranding names one (docs/branding-the-decks.md).
//   buildLessonSlides:  rebuilds every deck and slide image from the current stylesheets and pictures.
//   publishDecks:       gathers every deck, with its voice, an index page and the lessons table, for GitHub Pages.

dependencies {
    compileOnly(libs.spotbugs.annotations)
    testCompileOnly(libs.spotbugs.annotations)
}

val repoRoot = rootDir.absolutePath
val lesson = providers.gradleProperty("lesson")

val checkLessonDecks = tasks.register<JavaExec>("checkLessonDecks") {
    group = "verification"
    description = "Fails on lesson scene files, slides, narration and deck voices with mistakes a deck would show."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.DeckChecks"
    args(repoRoot)
    // Clips no slide uses are listed; -PremoveUnused=true removes them, a person's recordings too.
    systemProperty("video.removeUnused", providers.gradleProperty("removeUnused").orElse("false").get())
}

apply(from = rootDir.resolve("lessons/_shared/deck-settings.gradle.kts"))

val drawLessonSlides = tasks.register<JavaExec>("drawLessonSlides") {
    group = "documentation"
    description = "Draws a lesson's slides as images, for a quick look (-Plesson=<id>)."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.LessonDecks"
    val root = repoRoot
    val lessonId = lesson
    argumentProviders.add(CommandLineArgumentProvider { listOf("slides", root, lessonId.getOrElse("all")) })
}

// Slide decks: one HTML file per lesson, committed next to its scene file (-Plesson=<id>, or every lesson).
// -PlessonDeckPdf=true also prints each deck to a PDF with the browser, one slide per page.
tasks.register<JavaExec>("buildLessonDecks") {
    group = "documentation"
    description = "Writes each lesson's slide deck as HTML (and PDF with -PlessonDeckPdf=true)."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.LessonDecks"
    val root = repoRoot
    val lessonId = lesson
    val pdf = providers.gradleProperty("lessonDeckPdf").map { it.toBoolean() }.orElse(false)
    argumentProviders.add(CommandLineArgumentProvider {
        listOf("deck", root, lessonId.getOrElse("all")) + (if (pdf.get()) listOf("pdf") else emptyList())
    })
}

// A printable script for a person to voice a lesson's deck, where no speech engine runs (docs/decisions/0027): the
// file to save each clip as, the slide's title, its words with the pauses as directions, and pronunciation hints.
// -Plesson=<id>; -Pmissing=true lists only the slides with no clip yet. Written to build/recording-scripts/<id>.html.
// -Pbranding=true writes the script for a company's own opening and closing slides instead, from the branding folder
// lessonBranding names, to build/recording-scripts/branding.html.
tasks.register<JavaExec>("recordingScript") {
    group = "documentation"
    description = "Writes a printable script for a person to record a lesson's voice clips (-Plesson=<id>, or" +
        " -Pbranding=true for a company's own slides)."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.RecordingScript"
    val root = repoRoot
    val lessonId = lesson
    val missing = providers.gradleProperty("missing").map { it.toBoolean() }.orElse(false)
    val branding = providers.gradleProperty("branding").map { it.toBoolean() }.orElse(false)
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(root, if (branding.get()) "--branding" else lessonId.getOrElse("")) +
            (if (missing.get()) listOf("missing") else emptyList())
    })
}

// What each live command in a lesson's scene file prints, kept in lessons/<id>/media/<id>.outputs/ (01.txt, 02.txt and
// so on, and answer.txt for the README's exercise answer), with a cast of each run (01.cast) for the deck to play.
// Rerun after changing a lesson's live commands or the code they run. -Plesson=<id> (several with commas), or every
// lesson; -Plist prints the commands without running them; -PfromKept makes casts from the outputs already kept, at an
// even pace, for a lesson whose runs can't be repeated here (one that needs a container runtime).
// The live commands are Gradle builds of this same project, started from inside this build, one after another. They
// don't block on it: each runs in its own process with no daemon (-Dorg.gradle.daemon=false in GRADLE_OPTS, so the
// commands stay as written), so it never waits for this build's daemon or shares it, and without the configuration
// cache. This build holds the project's lock files (.gradle/) only while it reads or writes them, not while a task
// runs, and Gradle hands a held lock to another build that asks for it; so while this task waits for a live command,
// the command's build takes the locks it needs. (An earlier version of this task, whose live commands used a daemon,
// failed on the locks; this one keeps the same output as the same commands run from a shell, checked lesson by
// lesson.) The task declares no inputs or outputs, so it always runs.
tasks.register<JavaExec>("captureLessonOutputs") {
    group = "documentation"
    description = "Runs each live command in a lesson's scene file and keeps its output and cast (-Plesson=<id>)."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.capture.CaptureLessonOutputs"
    workingDir = rootDir
    val root = repoRoot
    val lessonId = lesson
    // Given bare (-Plist, -PfromKept) or as true; false turns them off.
    val listOnly = providers.gradleProperty("list").map { it != "false" }.orElse(false)
    val fromKept = providers.gradleProperty("fromKept").map { it != "false" }.orElse(false)
    argumentProviders.add(CommandLineArgumentProvider {
        val mode = if (listOnly.get()) "list" else if (fromKept.get()) "from-kept" else "capture"
        listOf(root, mode, lessonId.getOrElse("all"))
    })
}

// The published decks (docs/decisions/0014): every deck with its series links, voice clips and the asciinema player,
// an index page in the catalogue's order, and lessons.html, every lesson in one table. The Slide decks workflow
// publishes the folder on GitHub Pages. -Pout=<folder>, relative to the repository (by default build/published-decks);
// files already in the folder are kept, or replaced where the site has its own.
tasks.register<JavaExec>("publishDecks") {
    group = "documentation"
    description = "Gathers every deck, its voice, an index page and the lessons table into one folder (-Pout=<folder>)."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.publish.PublishDecks"
    val root = repoRoot
    val out = providers.gradleProperty("out").orElse("build/published-decks")
    argumentProviders.add(CommandLineArgumentProvider { listOf(root, File(root).resolve(out.get()).absolutePath) })
}

// The black-and-white picture set the ink look uses (docs/decisions/0015): for every picture name in
// lessons/_shared/slides/pictures/, a hand-drawn figure from figures/, chosen by the kind of slide, with a speech
// bubble of a few words, written to pictures/ink/. Rerun after adding a picture or changing a figure or a bubble's words.
tasks.register<JavaExec>("composePictures") {
    group = "documentation"
    description = "Writes the black-and-white picture set, pictures/ink/, from the figures and the colour set's names."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.fiftieshousewife.undertest.lessons.video.pictures.ComposePictures"
    args(repoRoot)
}

// One command to pick up revised stylesheets and pictures: rebuilds every lesson's deck and slide images (or one
// lesson's, with -Plesson=<id>). It always reruns, so edits are never missed.
// The decks need no slide images, so rebuilding them starts no browser; drawLessonSlides draws the images, one Chrome
// run per deck, for a quick look at one lesson (-Plesson=<id>).
tasks.register("buildLessonSlides") {
    group = "documentation"
    description = "Rebuilds the slide decks from the current stylesheets and pictures (no browser needed)."
    dependsOn("buildLessonDecks")
}

tasks.check {
    dependsOn(checkLessonDecks)
}

// The deck tools are one package: its classes share package-private methods, so it holds more than the usual 20.
underTest {
    maxClassesPerPackage = 34
}

// The deck's own script and styles are tested here (DeckListenTest drives deck.js), so a change to them reruns the tests.
// So is the home page's search, over every lesson's lesson.yaml and the catalogue (SearchExamplesTest), with its
// synonyms and example questions.
tasks.test {
    inputs.dir(rootDir.resolve("lessons/_shared/slides")).withPropertyName("sharedSlides")
    inputs.files(fileTree(rootDir.resolve("lessons")) {
        include("*/lesson.yaml", "CATALOGUE.md", "_shared/search-*.txt")
    }).withPropertyName("searchSources")
}
