# Lessons decisions

Decisions about how the lessons and their decks are made, in [MADR](https://adr.github.io/madr/) form, one small
decision per record. Decisions about the toolkit itself, and the decision guides it gives organisations, are in the
toolkit's own `docs/decisions/` and `decision-guides/`. Words follow [GLOSSARY.md](../../GLOSSARY.md). Keep the index
below in step when adding a record.

## How lessons are built

| Decision | Status |
|---|---|
| [One technique per lesson, shown as today and fixed with one switch](0001-one-technique-per-lesson-shown-as-today-and-fixed-with-one-switch.md) | accepted |
| [Each lesson names the toolkit techniques it teaches, and the build checks both repos agree](0007-each-lesson-names-the-toolkit-techniques-it-teaches-and-the-build-checks-both-repos-agree.md) | accepted |
| [Lesson work and decisions moved over from the toolkit are planned here](0008-lesson-work-and-decisions-moved-over-from-the-toolkit-are-planned-here.md) | accepted |
| [Build rules are copied into build-logic as convention plugins](0009-build-rules-are-copied-into-build-logic-as-convention-plugins.md) | superseded by [0047](0047-lessons-apply-the-published-java-conventions-plugin.md) |
| [Lessons apply the published java-conventions plugin](0047-lessons-apply-the-published-java-conventions-plugin.md) | accepted |
| [Lesson code meets the toolkit's full quality checks](0010-lesson-code-meets-the-toolkits-full-quality-checks.md) | accepted; updated by [0048](0048-code-a-lesson-shows-as-it-really-is-is-left-out-of-the-style-checks.md) |
| [Code a lesson shows as it really is is left out of the style checks](0048-code-a-lesson-shows-as-it-really-is-is-left-out-of-the-style-checks.md) | accepted |
| [Container tests skip without a container runtime, and must run in CI](0016-container-tests-skip-without-a-container-runtime-and-must-run-in-ci.md) | superseded by [0044](0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md) |
| [The lessons cover Java, for now](0019-the-lessons-cover-java-for-now.md) | accepted |
| [Lesson work is tracked in GitHub issues, loaded from a backlog file](0022-lesson-work-is-tracked-in-github-issues-loaded-from-a-backlog-file.md) | accepted |
| [The old command-line programs lesson may use forbidden APIs in its today code](0023-the-old-command-line-programs-lesson-may-use-forbidden-apis-in-its-today-code.md) | accepted |
| [Examples build on current Java, and each README says what to use on older Java](0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md) | accepted |
| [Every lesson has an exercise whose answer the build checks](0029-every-lesson-has-a-checked-exercise.md) | accepted; updated by [0054](0054-each-exercise-finds-a-bug-of-its-own.md) |
| [Each exercise finds a bug of its own](0054-each-exercise-finds-a-bug-of-its-own.md) | accepted |
| [A lesson that teaches a step of the toolkit's journey names that step's skill](0033-a-lesson-that-teaches-a-step-of-the-journey-names-that-steps-skill.md) | superseded |
| [Lessons teach established external frameworks](0034-lessons-teach-established-external-frameworks.md) | accepted |
| [Decks play live runs from casts, not recorded video](0035-decks-play-live-runs-from-casts-not-recorded-video.md) | accepted; updated by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Tools are Java Gradle tasks, and Python only serves the voice](0036-tools-are-java-gradle-tasks-and-python-only-serves-the-voice.md) | accepted |
| [Lessons are levelled by their technique, not their library](0037-lessons-are-levelled-by-their-technique.md) | accepted |
| [Lessons are grouped into ten stages, each asking one question](0053-lessons-are-grouped-into-ten-stages-each-asking-one-question.md) | accepted |
| [The shop's rules are the same in every lesson](0056-the-shops-rules-are-the-same-in-every-lesson.md) | accepted |
| [Example data uses names reserved never to reach anyone](0057-example-data-uses-names-reserved-never-to-reach-anyone.md) | accepted |
| [Examples use several currencies, and spoken amounts are words](0038-examples-use-several-currencies-and-spoken-amounts-are-words.md) | accepted |
| [Lessons start real services inside the test, and fail loudly](0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md) | accepted |

## Videos and slides

| Decision | Status |
|---|---|
| [Videos and decks are generated from text files, never edited by hand](0002-videos-and-decks-are-generated-from-text-files-never-edited-by-hand.md) | accepted; decks only since [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [The look is set by CSS, and the newspaper style is the default](0003-the-look-is-set-by-css-and-the-newspaper-style-is-the-default.md) | accepted |
| [Videos are recorded with VHS and voiced offline](0011-videos-are-recorded-with-vhs-and-voiced-offline.md) | superseded by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Scene length comes from the narration's words](0012-scene-length-comes-from-the-narrations-words.md) | superseded by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Slides are HTML pages pictured by the installed Chrome](0013-slides-are-html-pages-pictured-by-the-installed-chrome.md) | accepted; updated by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Decks are published on GitHub Pages, with their voice](0014-decks-are-published-on-github-pages-with-their-voice.md) | accepted; updated by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Pictures are hand-drawn figures from Open Peeps](0015-pictures-are-hand-drawn-figures-from-open-peeps.md) | accepted; updated by [0043](0043-each-lesson-shows-its-own-people-from-a-cast-of-fifty.md) |
| [Spoken words are fixed through a pronunciation list](0018-spoken-words-are-fixed-through-a-pronunciation-list.md) | accepted |
| [Recordings use their own Gradle daemon and show no personal paths](0020-recordings-use-their-own-gradle-daemon-and-show-no-personal-paths.md) | superseded by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Slides about a thing show it drawn in the speech bubble, and more people come from Open Doodles](0030-slides-about-a-thing-show-it-drawn-in-the-speech-bubble.md) | deprecated |
| [Diagrams are drawn in Excalidraw and exported in the build](0031-diagrams-are-drawn-in-excalidraw.md) | superseded by [0042](0042-test-maps-are-generated-from-a-text-file.md) |
| [Decks show their place in the series; lessons are not numbered](0032-decks-show-their-place-in-the-series-and-lessons-are-not-numbered.md) | accepted |
| [Voice fixes are made by ear, by clicking, in a review page](0039-voice-fixes-are-made-by-ear-in-a-review-page.md) | accepted |
| [Slides set up, scenes show, and bullets hold no code](0040-slides-set-up-scenes-show-and-bullets-hold-no-code.md) | accepted |
| [Lessons are decks with their voice, and the videos are removed](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) | accepted |
| [Test maps are generated from a text file, and drawn to look hand-drawn](0042-test-maps-are-generated-from-a-text-file.md) | accepted |
| [Language rules live in the glossary, and the checks apply the don't-say list](0052-language-rules-live-in-the-glossary-and-the-checks-apply-the-dont-say-list.md) | accepted |
| [The voice is made the same way every time, and each clip says who made it](0051-the-voice-is-made-the-same-way-every-time-and-each-clip-says-who-made-it.md) | accepted |
| [Each lesson shows its own people, from a cast of fifty](0043-each-lesson-shows-its-own-people-from-a-cast-of-fifty.md) | accepted; updated by [0046](0046-people-are-handed-out-along-the-series.md) |
| [People are handed out along the series, so neighbours differ and no two lessons show the same set](0046-people-are-handed-out-along-the-series.md) | accepted |
| [Problems found reviewing a deck are kept in one list, and checked once fixed](0058-problems-found-reviewing-a-deck-are-kept-in-one-list-and-checked-once-fixed.md) | accepted |

## Using the lessons in a company

| Decision | Status |
|---|---|
| [Lessons download nothing at run time from outside a company's repository manager](0004-lessons-download-nothing-at-run-time-from-outside-a-companys-repository-manager.md) | replaced by [Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md) |
| [Repository addresses are settings, and no account names appear on slides](0005-repository-addresses-are-settings-and-no-account-names-appear-on-slides.md) | accepted |
| [Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md) | accepted; its voice parts replaced by [0025](0025-companies-receive-finished-videos-and-never-run-the-voice.md), then [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md); updated by [0044](0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md) |
| [No lesson needs an AI tool](0024-no-lesson-needs-an-ai-tool.md) | accepted |
| [Companies receive finished videos and never run the voice](0025-companies-receive-finished-videos-and-never-run-the-voice.md) | superseded by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [What runs inside a company is kept apart from what voices the decks](0026-what-runs-inside-a-company-is-kept-apart-from-what-makes-videos.md) | accepted; updated by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Inside a company, a person records the voice](0027-inside-a-company-a-person-records-the-voice.md) | accepted; updated by [0041](0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md) |
| [Every inside step works on Windows, and CI proves it](0049-every-inside-step-works-on-windows-and-ci-proves-it.md) | accepted |
| [A lesson's tools come from Maven Central, or the technique gets no lesson](0050-a-lessons-tools-come-from-maven-central-or-the-technique-gets-no-lesson.md) | accepted |
| [A company brands every deck from one folder](0055-a-company-brands-every-deck-from-one-folder.md) | accepted |

## Finding lessons

| Decision | Status |
|---|---|
| [A search matches a problem, in plain words, to the lessons that help, on the published site and offline](0045-a-search-matches-a-problem-in-plain-words-to-lessons-offline.md) | accepted |

## Tools

| Decision | Status |
|---|---|
| [Liquibase 5 is used under the Functional Source License](0006-liquibase-5-is-used-under-the-functional-source-license.md) | accepted |
| [External skills are pinned in apm.yml and installed on a fresh clone](0017-external-skills-are-pinned-in-apm-yml-and-installed-on-a-fresh-clone.md) | accepted |
