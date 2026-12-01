# Using the lessons inside a company

Corporate machines usually fetch nothing straight from the internet. Libraries come through the company's repository
manager (such as Artifactory or Nexus), container runtimes are rarely allowed on laptops, browsers are installed
centrally, and traffic out goes through a proxy server. The lessons are built to work that way: this page lists what
a company takes, everything the lessons fetch, and the settings that route it. The decisions behind it:

- [Every lesson works inside a company](decisions/0021-every-lesson-works-inside-a-company.md)
- [No lesson needs an AI tool](decisions/0024-no-lesson-needs-an-ai-tool.md)
- [What runs inside a company is kept apart from what voices the decks](decisions/0026-what-runs-inside-a-company-is-kept-apart-from-what-makes-videos.md)
- [Inside a company, a person records the voice](decisions/0027-inside-a-company-a-person-records-the-voice.md)
- [Lessons are decks with their voice, and the videos are removed](decisions/0041-lessons-are-decks-with-their-voice-and-the-videos-are-removed.md)
- [Lessons start real services inside the test, and fail loudly](decisions/0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md)

## What a company takes, and what it runs

A company takes the whole repository. Inside, it builds and checks the lessons, changes them, and rebuilds their
decks, with the JDK, Gradle, its own Maven repository and its installed Chrome. It never runs the tool that voices the
decks, and it needs no AI tool: every lesson works deterministically.

| Part | Runs with | What it holds | Inside a company? |
|---|---|---|---|
| **Inside** | JDK, Gradle, the company's Maven repository, the installed Chrome | The lessons' code, READMEs, scene files, narration, slides, decks and their voice clips, kept outputs and casts, slide styles and pictures, the build's quality rules, the deck and lesson checks, deck building, slide pictures and PDFs | Yes |
| **Production** | Python, the Kokoro voice, ffmpeg, downloads from GitHub and PyPI | Reading narration aloud into each deck's voice clips, and the voice review | No: done by this repository, outside |
| **Maintainer** | GitHub's API and a token | This repository's own upkeep: the backlog and its issues, installing skills, the Pages workflow | No |

The deck tools are in two Gradle modules. `lessons/_shared/video-tools` is everything a company runs: the checks,
deck building and the recording script (`./gradlew check`, `buildLessonDecks`, `recordingScript`).
`production/deck-voice` reads narration aloud (`buildLessonDeckVoice`, `setUpLessonVoice`), and is never run in a
company: leave the `production/` folder out of the
company's copy, and the build includes it only where the folder is there. The inside module doesn't depend on it, so
the compiler keeps the two apart.

## What the lessons fetch, and how to route it

| What | Fetched from by default | Inside a company |
|---|---|---|
| Gradle itself | `services.gradle.org` (`gradle/wrapper/gradle-wrapper.properties`) | Point `distributionUrl` at the repository manager's copy of the Gradle distribution |
| Libraries and Gradle plugins | Maven Central and the Gradle Plugin Portal (`settings.gradle.kts`) | A Gradle init script in `~/.gradle/init.d/` that replaces both with the repository manager |
| JDK 25 | Only if none is installed: the Foojay resolver in `settings.gradle.kts` | Install the approved JDK, and set `org.gradle.java.installations.auto-download=false` |
| Container images | Nothing: no lesson needs a container runtime | Nothing to do: see [No containers needed](#no-containers-needed) |
| PostgreSQL for [real databases in tests](../lessons/real-databases-in-tests/README.md), [database changes with Liquibase](../lessons/database-changes-with-liquibase/README.md) and [black-box tests of a whole application](../lessons/black-box-tests/README.md) | Maven Central: embedded PostgreSQL ships the server in jars, one for each operating system (`embedded-postgres-binaries-*`, its version set by `embedded-postgres-binaries-bom`) | The repository manager, like any library: nothing more to do, and no container runtime needed |
| Browser for slides and decks | Nothing: uses the installed Google Chrome | Name another approved browser with `lessonBrowser=<program>` |
| Browser for browser tests (Playwright, planned) | Playwright downloads its own browsers on first use | Set `PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1` and launch the installed Chrome (`setChannel("chrome")`) |
| Gatling's check for a newer version (the load tests lesson) | At the start of a run, Gatling asks Maven Central for its latest version number, to print a notice if there is one; it gives up after a second and carries on. Its warm-up request to its own website is switched off in the lesson's `gatling.conf` | Nothing to do: the run doesn't need the answer, and downloads nothing |

Nothing else is fetched inside a company: the voice is never run there. Gatling's version check, above, only asks.

## No containers needed

No lesson needs Docker or any other container runtime. The three lessons with a real database,
[real databases in tests](../lessons/real-databases-in-tests/README.md),
[database changes with Liquibase](../lessons/database-changes-with-liquibase/README.md) and
[black-box tests of a whole application](../lessons/black-box-tests/README.md), start real PostgreSQL inside the test
with embedded PostgreSQL. Its binaries are jars, one for each operating system, fetched from the repository manager
like any library: those for amd64 processors by default, and for Apple silicon Macs one more
(`embedded-postgres-binaries-darwin-arm64v8`). A repository manager that proxies Maven Central has them all.

The database tests never skip. If PostgreSQL can't start (a locked-down machine that forbids a local process its
shared memory, say), they fail and print why, so a missing database can't pass for a working one
([why](decisions/0044-lessons-start-real-services-inside-the-test-and-fail-loudly.md)).

If your production database is Oracle, SQL Server or DB2, embedded PostgreSQL stands in only for standard SQL. The
routes to your real database inside a company (a container where allowed, a free developer edition packaged by IT, a
shared test database, or CI only) are in
[real databases in tests](../lessons/real-databases-in-tests/README.md#your-database-isnt-postgresql).

## Proxy servers

These lessons have been built and tested behind an authenticating proxy. What needs setting:

- **Gradle doesn't read the `HTTPS_PROXY` environment variable.** Put the proxy in `~/.gradle/gradle.properties`, so
  it never reaches the repository:

  ```properties
  systemProp.https.proxyHost=proxy.example.com
  systemProp.https.proxyPort=8080
  systemProp.https.proxyUser=me
  systemProp.https.proxyPassword=secret
  systemProp.http.nonProxyHosts=localhost|127.0.0.1|*.example.com
  ```

  Usually the repository manager is inside the network, so Gradle needs no proxy at all once the init script points at
  it.
- **Java refuses basic proxy authentication for HTTPS by default.** If the proxy asks for a user name and password,
  also set `systemProp.jdk.http.auth.tunneling.disabledSchemes=` (empty), or use the company's proxy that
  authenticates by other means.
- **Keep `localhost` out of the proxy.** Several lessons start a small web server on the test machine (WireMock, the
  JDK's web server) and call it. Java skips the proxy for `localhost` by default; if your company sets
  `http.nonProxyHosts`, make sure it still includes `localhost|127.0.0.1`.

## Licences

Everything the lessons use is under the Apache, MIT, BSD or Eclipse licences, except Liquibase 5, which uses the
Functional Source License (FSL-1.1-ALv2), becoming Apache 2.0 after two years; check your company accepts it. See
[Liquibase 5 is used under the Functional Source License](decisions/0006-liquibase-5-is-used-under-the-functional-source-license.md).

KeY, the verifier in [formal verification](../lessons/formal-verification/README.md), is under the GNU General Public
License, version 2 (GPL-2.0). The lesson uses it only as a test dependency, to prove code in its tests, and ships
nothing built with it, so its terms on distributing software don't apply. Some companies still restrict GPL tools on
their machines or in their repository managers; check yours allows it. Princess and Ostrich, the solvers its exercise uses, are
under BSD-3-Clause, and JavaSMT under Apache 2.0.

## The decks and their voice

Each lesson's **voiced deck** is the lesson: its slides with the narration read aloud (Listen, or V), and its live runs
played from their casts. The voice is Kokoro, an open-weight AI speech model, run here on the machine that voices the
decks; nothing it reads leaves that machine, and no company runs it. The clips are committed beside each deck, so a
company takes them with the repository and its decks play as they are, published on its own site
([branding the decks](branding-the-decks.md) says how).

A company that changes a lesson changes the code, README, scene file, slides and narration, rebuilds and checks the
deck, and has a person record the changed slides (below). For the machine voice, the change comes back here as a pull
request and is voiced with the next release. Your branding lives in your own repo, never in this one.

## Voicing a changed slide: a person records it

No speech engine runs inside a company. When a company changes a slide's narration, a person records it:

- **Each slide's clip** lives in the lesson's `media/<lesson>.deck-voice/` folder, named by the slide's written words,
  so a clip is only needed again when the words change. The deck plays the clip that matches each slide, and stays
  silent on a slide with none. A clip that isn't listed in that folder's `voices.txt` counts as a person's recording,
  and the build never reads it again or removes it. To say whose it is, add a line `<clip file> person <name>`;
  `./gradlew check` then reports each deck's mix of voices by name. A recorded voice is personal data, so name people
  only with their agreement.
- **What to record:** `./gradlew :lessons:video-tools:recordingScript -Plesson=<lesson> -Pmissing=true` writes a
  printable script, `build/recording-scripts/<lesson>.html`, of the slides with no clip: the file name to save each
  as, the slide's title, its words with the pauses as directions, and hints from the pronunciation list. Leave out
  `-Pmissing=true` for every slide. A clip may be `.m4a`, `.wav` or `.mp3`; Windows' Sound Recorder saves `.m4a`.
  `./gradlew check` lists slides still without a clip, and clips no slide uses (removed with `-PremoveUnused=true`).
- **How to record:** one person per lesson, with the same microphone and room; one take per clip, with the silence
  trimmed from both ends; and the loudness levelled to about −16 LUFS, the usual level for speech, for example with
  Audacity's loudness normalisation. Re-recording one slide of a lesson voiced by someone else, or by Kokoro, leaves
  two voices in one deck; record the whole lesson when that matters.
- **Recordings stay in the company.** A person's recorded voice is that person's personal data. A company's changes to
  code, slides or narration can come back here as a pull request, but its recordings come back only if the person
  agrees in writing.

## Links on slides

Each lesson's closing slide links to its test code and examples through the `lessonsRepoUrl` setting, and a slide that
names a page of the toolkit links it through `toolkitRepoUrl`. Point them at your own copies, for example on an
internal Git server; unset, slides describe the repositories without an address.
