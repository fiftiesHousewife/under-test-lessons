# Agent guide

Guidance for any AI coding assistant working in this repo, and for the people directing it.

**What this repo is:** lessons on testing techniques for [under-test](https://github.com/fiftiesHousewife/under-test),
each with a runnable example and a narrated slide deck. The toolkit itself (decision guides, technique rules, tools)
lives in that repo; link to it by full URL.

## Words and references
- Follow [GLOSSARY.md](GLOSSARY.md), which adds the lessons' own words to the toolkit's word list: plain English, no
  ordinary words given special meanings, industry terms explained on first use.
- Refer to anything by its **name, as a link**, never by a code or number. No dates in titles or text.
- No account names, personal paths or package names on slides or in decks; repository addresses are the
  `lessonsRepoUrl` and `toolkitRepoUrl` settings.

## Where things are
| Path | What |
|---|---|
| [`lessons/`](lessons/README.md) | One folder per lesson; [the catalogue](lessons/CATALOGUE.md) is the plan |
| `lessons/_shared/` | Slide styles, themes and pictures, `junit-in-your-build.gradle.kts` (the JUnit set-up decks show for copying), and `video-tools`: the checks of scene files, slides and narration, keeping live runs' output and their casts, the black-and-white picture set, slide pictures and decks, and publishing the decks, which run anywhere, inside a company included |
| `production/deck-voice/` | The deck's voice: reads narration aloud into each deck's clips (Python, the Kokoro voice, ffmpeg); run only on the machine that voices the decks, never inside a company; the build works without this folder |
| [`production/voice-review/`](production/voice-review/README.md) | The voice review: a page to hear what the voice says and change its emphasis, pauses and words by clicking, saved to the pronunciation list and the narration, and the decks' review mode, whose Problem button keeps problems in [`review/problems.md`](review/problems.md); Java, with one small Python helper, `voice_helper.py`, to reach the Kokoro voice; production only, like deck-voice |
| [`docs/decisions/`](docs/decisions/README.md) | This repo's decisions, in MADR form |
| [`plan/lessons-backlog.yaml`](plan/lessons-backlog.yaml), [`docs/BACKLOG.md`](docs/BACKLOG.md) | Work in hand: the backlog file, loaded into GitHub issues, and the page generated from them |
| [`docs/using-inside-a-company.md`](docs/using-inside-a-company.md) | Repository manager, own container images, proxies, licences |
| [`docs/research/`](docs/research/technology-gap-review.md) | Research behind the lesson plan |
| [`GLOSSARY.md`](GLOSSARY.md) | The words lessons use, on top of the toolkit's word list |
| `gradle/libs.versions.toml`, `gradle.properties` | Every library's version, and the settings of [java-conventions](https://github.com/fiftiesHousewife/under-test-java-conventions), the published plugin every project applies for its quality checks and test summaries |
| `tools/` | Helpers: installing external skills, the lesson checks, and the build's failure annotations, which say on a failed CI run why it failed |
| [`.github/skills/`](.github/skills/) | This repo's own skills, listed below |

## Which group each step is in
Every step belongs to one of three groups ([decision](docs/decisions/0026-what-runs-inside-a-company-is-kept-apart-from-what-makes-videos.md)).
**Inside** steps need only the JDK, Gradle, a Maven repository and the installed Chrome, so they run in a company too.
**Production** steps voice the decks (Python, Kokoro, ffmpeg) and run only on the machine that voices them.
**Maintainer** steps keep this repository in order, with GitHub's API and tokens.

| Step | Command | Group |
|---|---|---|
| Check everything | `./gradlew check` | Inside |
| Check scene files, slides, narration and deck voices | `./gradlew :lessons:video-tools:checkLessonDecks` | Inside |
| Rebuild decks (no browser needed) | `./gradlew :lessons:video-tools:buildLessonDecks` | Inside |
| Draw one lesson's slides as pictures, for a quick look (starts Chrome once per deck) | `./gradlew :lessons:video-tools:drawLessonSlides -Plesson=<id>` | Inside |
| A script for a person to record the voice | `./gradlew :lessons:video-tools:recordingScript -Plesson=<id>` | Inside |
| Brand every deck from a company's folder ([how](docs/branding-the-decks.md)) | `-PlessonBranding=<folder>` on the deck steps, or `lessonBranding` in `gradle.properties`; `recordingScript -Pbranding=true` for its own slides' script | Inside |
| Keep what live commands print, and their casts the decks play (`-Plist` lists them; `-PfromKept` makes casts from kept output, for runs that can't be repeated) | `./gradlew :lessons:video-tools:captureLessonOutputs -Plesson=<id>` | Inside |
| Gather every deck, its voice, an index page and the lessons table, as GitHub Pages publishes them | `./gradlew :lessons:video-tools:publishDecks -Pout=<folder>` | Inside |
| Rebuild the black-and-white picture set, `pictures/ink/`, after adding a picture or changing a figure | `./gradlew :lessons:video-tools:composePictures` | Inside |
| Voice a deck | `./gradlew :production:deck-voice:buildLessonDeckVoice -Plesson=<id>` | Production |
| Set up the voice | `./gradlew :production:deck-voice:setUpLessonVoice` | Production |
| Hear and fix what the voice says, by clicking | `./gradlew :production:voice-review:reviewVoice`, then http://localhost:8765/ ([how](production/voice-review/README.md)) | Production |
| Review a deck and mark its problems: while the voice review runs, a deck shows Problem (or X), kept in [`review/problems.md`](review/problems.md); fixed ones are checked with Check fixes ([how](production/voice-review/README.md#review-a-deck-and-mark-its-problems)) | `reviewVoice` running, then open any deck | Production |
| Sync the backlog into issues and `docs/BACKLOG.md` | The Backlog sync workflow, after a push that changes `plan/lessons-backlog.yaml` (or run it by hand in Actions) | Maintainer |
| Install external skills | `python3 tools/install-skills.py` | Maintainer |

## Adding a lesson
Follow [write-a-technique-lesson](.github/skills/write-a-technique-lesson/SKILL.md): design the lesson as one row of the
catalogue, build today's code and the fix behind `-Pcode=today`, write the README, then the slides, narration and
scene file (`media/<id>.scenes`), keep the live runs' output (`captureLessonOutputs`), and rebuild the deck. Give its
`lesson.yaml` the `problems:` list every lesson must have, three to six problems it solves in a reader's own words, which the home page's
search matches ([decision](docs/decisions/0045-a-search-matches-a-problem-in-plain-words-to-lessons-offline.md)), and
add two example questions it must find to `lessons/_shared/search-examples.txt`. The plan
of lessons to add is in [the catalogue](lessons/CATALOGUE.md); work in hand is in [the backlog](docs/BACKLOG.md),
worked with [work-on-an-item](.github/skills/work-on-an-item/SKILL.md).

## Skills
| Skill | Use it to |
|---|---|
| [write-a-technique-lesson](.github/skills/write-a-technique-lesson/SKILL.md) | Write a technique lesson and example |
| [write-lesson-slides-and-narration](.github/skills/write-lesson-slides-and-narration/SKILL.md) | Write a lesson deck's story: slides, scenes and narration |
| [make-a-lesson-deck](.github/skills/make-a-lesson-deck/SKILL.md) | Write a lesson's scenes, keep its live runs, check, build and voice its deck |
| [work-on-an-item](.github/skills/work-on-an-item/SKILL.md) | Pick up an item from the backlog and finish it |
| grilling (installed by APM) | Interview a person about a decision. In Claude Code, ask one question at a time with the AskUserQuestion tool |
| grill-with-docs, with domain-modeling (installed by APM) | Grill a decision against the repo's docs, then record it. Records go in [`docs/decisions/`](docs/decisions/README.md), in MADR form, numbered on from the last, with a line in its index; never `docs/adr/`. New words go in [GLOSSARY.md](GLOSSARY.md), never a glossary of the skill's own |
| architecture-decision-records (installed by APM) | The mechanics of writing a MADR record in [`docs/decisions/`](docs/decisions/README.md) |

External skills are declared in [`apm.yml`](apm.yml), pinned, and installed by `python3 tools/install-skills.py`: with
APM (the Agent Package Manager) it runs `apm install`; without it, it fetches each pinned folder with git over HTTPS,
from GitHub or from a company's mirror (`SKILLS_GIT_BASE`). It also links this repo's own skills from `.github/skills/`
into `.claude/skills/`, since Claude Code reads only the latter (GitHub Copilot reads `.github/skills/` itself). Claude
Code runs it at the start of every session; with other assistants, run it once after cloning.

## Code standards (enforced by `./gradlew check`)
| Standard | Enforced by |
|---|---|
| Line coverage at least 80% per project (raise it with `quality.minLineCoverage`) | JaCoCo coverage verification |
| No method with more than two paths no test runs (`underTest.maxUntestedPaths`) | JaCoCo coverage verification |
| No more than **three parameters** for any method or constructor. Use a Lombok `@Builder` instead | Checkstyle `ParameterNumber`, PMD `ExcessiveParameterList` |
| No record with more than three components. Use a Lombok `@Builder` class instead of a large record | Checkstyle `RecordComponentNumber` |
| A test with more than one assertion wraps them in `assertAll(...)` | PMD rule `MultipleAssertionsMustUseAssertAll` |
| Logging through Lombok `@Slf4j` (SLF4J API, Log4j 2 at run time). No `System.out`, no `java.util.logging` | forbidden-APIs check |
| Time comes from an injected `java.time.Clock`, never `now()` or `currentTimeMillis()` | forbidden-APIs check |
| No unsafe, deprecated, internal or non-portable JDK APIs, and no reflection tricks | forbidden-APIs bundled signatures |
| Methods short and simple: cyclomatic complexity 10 or less, cognitive complexity 15 or less, 50 lines or fewer | Checkstyle and PMD |
| No copy-pasted code (50 tokens or more), within a project or between projects; a lesson that keeps its own copy of a helper other lessons have, so it reads alone, sets `underTest { copiesAcrossProjects = false }` | PMD's copy-paste detector (`cpdCheck`, `cpdAcrossProjects`) |
| No package cycles: a source set's packages never import each other in a cycle | `checkPackageCycles` |
| A regular expression is a constant `Pattern`: no `String.replaceAll`, `replaceFirst` or `matches` | forbidden-APIs check |
| No unused code; types imported, never written in full; static fields, then instance fields, then constructors, then methods | PMD and Checkstyle |
| A comment says more than its code: a Javadoc first sentence, `@param` tag or `//` comment that only repeats a name fails, and Javadoc is never required | PMD |
| No bug patterns or security bugs | SpotBugs with FindSecBugs, and Error Prone in the compiler |
| Dependencies kept current (pre-releases ignored) | Ben Manes versions plugin: `./gradlew dependencyUpdates`; checked in CI, failing if `quality.failOnStaleDependencies=true` |
| Local variables `final` where not reassigned; braces always; no star imports | Checkstyle |
| Versions only in [`gradle/libs.versions.toml`](gradle/libs.versions.toml) | Review |
| New tools are Java Gradle tasks; Python only where the voice library needs it ([decision](docs/decisions/0036-tools-are-java-gradle-tasks-and-python-only-serves-the-voice.md)) | Review |
| The voice's Python (`production/`: `speak-kokoro.py` and the review's `voice_helper.py`) passes ruff's checks and format, with the settings in `production/ruff.toml`, and its tests | `lintVoicePython`, `testDeckVoice` and `testVoiceHelper`, in `check` where `production/` is present |
| Ids use the `io.github.fiftieshousewife` namespace | Review |

Tests that need a real service start it inside the test from a library in the repository manager (embedded PostgreSQL
for a database), in the ordinary `test` suite, and fail loudly if it can't start: no lesson needs a container runtime,
and nothing skips ([decision](docs/decisions/0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md)).

## Before you finish
Check every slide and narration you changed against [GLOSSARY.md](GLOSSARY.md), its word list and its "Writing
for the voice" rules. Run `./gradlew check`. It must pass. In a Claude Code sandbox, run it as a bare command (`./gradlew check --no-daemon`,
with no `cd` before it or pipe after it), so it runs outside the sandbox and PMD and Checkstyle can start their
workers. Rebuild the decks (`./gradlew :lessons:video-tools:buildLessonDecks`; it needs no browser) when slides, narration, a scene file or a lesson's code change; after a change to a live run or the
code it runs, keep its output again first (`./gradlew :lessons:video-tools:captureLessonOutputs -Plesson=<id>`). Then commit, and push with a plain `git push` when the person says. After a push that changes
`plan/lessons-backlog.yaml`, the Backlog sync workflow updates the issues and commits `docs/BACKLOG.md`, so pull before
the next change.
