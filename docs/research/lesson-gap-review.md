# Lesson gap review: skipped steps and technologies without supporting detail

A read-only review of all 45 lesson folders against AGENTS.md, the write-lesson-slides-and-narration skill and
decision 0040. testing-old-java-code is the overview deck. It has no scenes, so only its test-map line applies.

## Patterns across the series

1. **Two intro slides where the skill asks for five.** About 35 decks have only the opener and the example slide. The
   skill's story steps 3 to 5 (the problem in the example, the fix, how the tool works) are squeezed into one opener
   sentence. The result:
   - the main tool gets a single clause ("X is a library that...");
   - the bug's cause is first said in the "code under test" scene, after code is already on screen.

   This is the black-box fault, and it repeats across the series. The decks that do it right have extra intro slides:
   concurrency-tests, fuzzing, generated-test-data, load-tests, metamorphic-tests, formal-verification, and partly
   message-consumers, masking-captured-data and behaviour-as-examples. **Series fix:** in each two-slide deck, add a
   "The problem" slide (the symptom and its cause in plain words, using the example's numbers). Where a library is
   used, also add a "How <tool> works" slide.
2. **No version catalogue scene:** black-box-tests, in-memory-databases, mockito-well-used, fake-behind-an-interface
   and coverage-of-changed-code. **Catalogue scene that misses libraries the lesson uses:** spring-tests-in-slices
   (`/spring-boot/` leaves out wiremock-standalone and h2) and database-changes-with-liquibase (`/liquibase/` leaves
   out testcontainers, postgresql and h2).
3. **Build steps that a live run depends on, never shown:** fuzzing (the agent jar and the `fuzz` task), mutation-testing
   and coverage-of-changed-code (the `pitest` task comes from the house java-conventions plugin, so the deck has
   nothing a viewer can copy), and capturing-with-logbook (the `approvalSummary` task is named in the narration).
4. **No deck has a system diagram.** A test map per lesson is proposed at the end. Each deck's `Picture:` slot on the
   example slide is the natural home for it.

## Summary

| Lesson | Severity | Main gaps |
|---|---|---|
| black-box-tests | major | No catalogue scene. WireMock and H2 never set up on their own. The bug's cause comes after the code. Never says why black-box rather than unit |
| spring-tests-in-slices | major | Spring Boot, slices, WireMock, H2 and Mockito each get a clause at most. The slices "win" only because one test checks exactly |
| recorded-http-responses | major | A second problem (personal data) appears mid-deck. The recording scene packs in 2 servers, a recorder and masking. Why it records from a local stand-in is never said |
| coverage-of-changed-code | major | No PIT or JaCoCo set-up. The stated problem (the whole-module gate fails) is never shown. The switch and the PIT set-up share one scene |
| batch-file-in-file-out | major | Spring Batch explained in one clause. The whole-job scene does 4 things. Masking with HMAC arrives unannounced |
| fuzzing | major (set-up only) | The agent jar and the `fuzz` task are never shown, yet Scene 6 runs `:fuzz`. Otherwise exemplary |
| contract-tests-between-teams | minor | No "how Pact works" slide. The consumer pact scene does 4 things. "Provider state" first appears in Scene 9 |
| mutation-testing | minor | The PIT plugin is "already there", from the house plugin: nothing a viewer can copy |
| openapi-response-checks | minor | OpenAPI and REST Assured not explained in the intro |
| capturing-with-logbook | minor | ApprovalTests only in a bullet until Scene 6. The approval summary task is never shown |
| database-changes-with-liquibase | minor | The catalogue scene shows only Liquibase. Testcontainers gets one clause |
| fake-behind-an-interface | minor | Mockito used with no set-up or explanation. The ArchUnit rule is in the build and the closing slide but never shown |
| mockito-well-used | minor | No catalogue scene. The build file is tucked into Scene 1 beside the interface |
| in-memory-databases | minor | No catalogue scene, though Scene 1 says "from the version catalogue" |
| masking-captured-data | minor | Why fixed-text masking breaks the tests is first said in the run |
| finding-flaky-tests | minor | The waiting test's result appears in a run before the test is shown |
| property-based-testing | minor | "Shrinks" used without explanation |
| anti-patterns-in-existing-tests | minor | How the tests find the register (build lines 32 to 40) is not shown |
| checking-outgoing-requests, outside-in-http-tests, slow-and-failing-dependencies, structured-output-comparison, replacing-hard-wired-dependencies, real-databases-in-tests, embedded-jakarta-ee-tests, feature-flags, message-consumers, characterisation-tests, architecture-rules, old-command-line-programs, behaviour-as-examples, differential-testing, dynamic-tests, nested-tests, parameterised-tests, junit-extensions, junit-tags, junit-temporary-folders, concurrency-tests, load-tests, generated-test-data, metamorphic-tests, formal-verification | none | They still have the series-wide two-slide intro, where it applies |
| testing-old-java-code | n/a | Overview deck, no scenes |

## Findings, worst first

### black-box-tests (major; being reworked, so brief)
- Scene 1 shows only the build file. Add a scene before it: `libs.versions.toml` `/h2|wiremock|rest-assured/`
  (lines 12, 13, 21, 97, 105, 107).
- The cause (no commit) is first said in Scene 3. Add a "The problem" intro slide: "the service answers 201 Created,
  but never commits, so the database throws away both rows."
- Scene 5 does three jobs: it starts WireMock, writes the settings file with H2 in it, and starts the service. Split it:
  - WireMock as the warehouse, in its own scene (with an intro sentence on what WireMock is);
  - H2 as the service's database, with its address in the settings file;
  - the service started through its entry point.
- Never says why black-box rather than unit. Add a slide contrasting the frames:
  - the unit test's subject is `OrderTaking`, with a list standing in for the database, so the missing commit can't be
    seen;
  - the black-box test's subject is the shipped process, with only the warehouse stood in for, so the rows really
    written are checked.

### spring-tests-in-slices (major)
- Spring Boot itself is never explained. Neither is what a slice starts (`@WebMvcTest`, `@DataJpaTest`, `@JsonTest`):
  the opener has one clause. Add an intro slide "What a slice starts", with one line per slice and the whole
  application for contrast.
- Scene 1: the pattern `/spring-boot/` leaves out `wiremock-standalone` (line 164) and `h2` (line 105). Widen it to
  `/spring-boot|wiremock-standalone|^h2/`.
- Scene 2 shows 9 dependencies with no zoom. Zoom in on lines 14 to 20, and say which starter brings which slice.
- Scene 4 (`WholeApplication 21-43`) buries the WireMock courier and the property that hands over its address inside
  the weak tests' base class. Give WireMock its own note or scene.
- Scene 5: Mockito stands in for the service without being named as a technology. Scene 6: H2 is just "an in-memory
  database". Name both, and say why each is there.
- **The technique's point is muddled.** Narration item 4 says "tests like these tend to check loosely". Only the JSON
  slice catches the bug, and only because it checks field by field, which a whole-application test could also do.
  Either:
  - say plainly that slices are for speed and focus, and show it (the time of the whole-application suite against
    the slices); or
  - pick a fault that a whole-application test can't easily reach.

### recorded-http-responses (major)
- The intro announces one problem (rare answers). Scenes 7, 9 and 10 add a second one: personal data in the
  recordings. Add it to the opener's bullets and narration, or move it out to masking-captured-data.
- Scene 6 packs in two WireMock servers, the recorder, a local stand-in "supplier" and masking. It never says why it
  records from a stand-in rather than the real supplier: the lesson has no account. Split it into:
  - how recording works: the recorder sits between client and supplier, and saves each pair;
  - why the lesson's "real" supplier is a stand-in on this machine.
- Scene 10 repeats masking-captured-data's keyed substitutes. Say so, and link that lesson.
- Awaitility is in the build (line 9) but never mentioned. Explain it or drop it.

### coverage-of-changed-code (major)
- No catalogue or plugin scene for PIT or JaCoCo. The `pitest` task comes from the house java-conventions plugin
  (build file line 26). Add the gradle-pitest-plugin set-up as its own scene (catalogue lines 39, 40, 45 and 127), as a
  viewer would write it, or reuse mutation-testing's set-up scene.
- The opener promises "a coverage rule that every change fails", but no scene runs it. Add a live run of the
  whole-module JaCoCo gate failing on today's module, before Scene 1's narrowing. Also run the changed-classes gate
  from Scene 4 at least once: it is never run.
- Scene 2 mixes the today/fixed switch (lines 23 and 24) with PIT's class exclusion. Keep the switch out of the
  viewer's path (it is lesson plumbing), or give it its own note.
- PIT's idea of planting bugs is assumed from mutation-testing. Add one intro slide recapping planted bugs and
  survivors.

### batch-file-in-file-out (major)
- Spring Batch gets one clause in the example slide. The job's shape (reader, processor, writer, and the chunks it
  writes in) first appears in Scenes 3 and 4. Add an intro slide "How a Spring Batch job runs".
- The problem's cause (today's writer leaves the closing line out, and also restarts the file for each chunk) is first
  told in Scene 4. Put it in a "The problem" slide. Then either use the chunk fault or drop it: narration item 4 says
  "the tests here never check" it.
- Scene 7 (`WholeJobTest 21-38`, `48-62`) does four things: the Spring Batch test annotation and launcher, `@TempDir`,
  the job's settings, and the comparison of records. Split it into "starting the real job in a test" and "comparing the
  file as records".
- Scene 8 adds a second technique, masking real data with HMAC, unannounced. Either announce it in the intro and link
  masking-captured-data, or drop it.

### fuzzing (major, set-up only)
- Scenes 1 and 2 show the catalogue and the dependency. The build steps the runs need are never shown:
  - the agent jar (`jazzerAgentJar`, build file lines 23 to 35);
  - the shared `fuzzing()` set-up with `-javaagent` (lines 40 to 49);
  - the `fuzz` task with `JAZZER_FUZZ=1` (lines 67 to 77).

  Yet Scene 6 runs `:fuzz`. Add "Step 3: start the tests with Jazzer's agent" (as concurrency-tests does) and "Step 4:
  the fuzz task, which turns searching on".

### contract-tests-between-teams (minor)
- No slide on how Pact works. Add one with four steps:
  - the consumer test writes interactions against Pact's stand-in;
  - that run writes the pact file;
  - the file is published as a versioned artifact;
  - the provider's build replays it.
- Scene 7 combines the annotations, the interaction, Pact's stand-in server and the file it writes. Split the
  interaction from the test that runs the client.
- "Provider state" first appears in narration item 9. Introduce it on the new slide.

### mutation-testing (minor)
- Scene 2's notes say the plugin adds the `pitest` task and "the lesson's build has the task already". It comes from
  the house conventions plugin, so a viewer can't copy it. Show a real plugin set-up in its own scene: the
  `info.solidsoft.pitest` plugin and its `pitest { junit5PluginVersion; targetClasses }` block, as in a README snippet.
  Keep the switch scene separate.

### openapi-response-checks (minor)
- The opener never says what OpenAPI is. The idea arrives in Scene 3. Add a sentence to the opener: "a published
  description, in YAML, of every path, status and field".
- REST Assured is first named in Scene 2 ("beside REST Assured") and never explained. Add a clause, or point to
  outside-in-http-tests.

### capturing-with-logbook (minor)
- ApprovalTests is in the opener's bullets but not its narration. Received and approved files are first explained in
  narration item 6. Add a sentence to the opener.
- Narration item 7 cites "the approval summary", a Gradle task (build file lines 24 onwards) that no scene shows.
  Show it or drop the mention.
- Scene 1 mixes Logbook with the old service's own Jetty and HttpClient. Say clearly which libraries belong to the
  example and which to the technique.

### database-changes-with-liquibase (minor)
- Scene 1 shows only `/liquibase/`. Widen it to `/liquibase|testcontainers|postgresql|^h2/` (lines 19 to 21 and 101
  to 105).
- Testcontainers gets one clause in the opener. Either add a line on "a container is a private copy of PostgreSQL,
  thrown away after", as real-databases-in-tests has, or link that lesson.

### fake-behind-an-interface (minor)
- Scene 3's mock test uses Mockito with no catalogue or build scene and no explanation. Add a build scene (build line
  9), or a note pointing to mockito-well-used.
- The ArchUnit rule is in the build (line 10) and the closing slide, but no scene shows it. Show it, or drop it from
  the closing slide.

### mockito-well-used (minor)
- There is no catalogue scene, and the build file shares Scene 1 with the `CardPayments` interface. Add a catalogue
  scene (`/mockito/`, lines 10 and 95) and give the build its own scene.
- "Fake" is first used in Scene 4. Say it on the fix slide too: "a fake order book, one mock where money leaves".

### in-memory-databases (minor)
- Scene 1's note says "from the version catalogue", but only the build file is shown. Add `/^h2/` (lines 21 and 105).

### masking-captured-data (minor)
- The opener says "masked test data, and the tests go wrong". Why (one fixed word merges every customer and account)
  is first shown in Scene 6's run. Say it on an intro slide, with the example's numbers: 4 customers become 1.

### finding-flaky-tests (minor)
- Scene 6's run includes the waiting test, and narration item 7 reports its 5 passes. But `WaitingTest` is not shown
  until Scene 7. Move Scene 7 before the busy run, or re-run after it.

### property-based-testing (minor)
- Narration item 6 says jetCheck "shrinks" the failure without explaining it. Add a sentence or a bullet: it reduces a
  failing input to the smallest one that still fails.

### anti-patterns-in-existing-tests (minor)
- The register reaches the tests through a system property (build file lines 32 to 40). Scene 2 shows lines 10 to 30
  only. Add the lines that hand the register to the tests.

## Test maps, one per lesson

Format: the system's parts; what each test the lesson contrasts treats as its subject; the stand-ins at its edges.

- **black-box-tests:** client, order service (web, rules, tables), H2 database, warehouse service.
  - Unit test: the order-rules class, with a stand-in warehouse and a list for the database.
  - Black-box test: the whole shipped process, with REST Assured outside, WireMock as the warehouse and a real H2 file.
- **spring-tests-in-slices:** controller, service, repository with its database, Jackson, courier client and courier.
  - Whole-application test: all of it, with WireMock as the courier.
  - Web slice: controller only, with Mockito as the service.
  - Data slice: repository and H2.
  - JSON slice: Jackson only.
- **recorded-http-responses:** postcode client and supplier service.
  - Real test: client and real supplier, skipped without the network.
  - Recording: client, then WireMock recorder, then supplier (a stand-in here), saved to files, then masking.
  - Replay test: client with WireMock serving the files.
- **coverage-of-changed-code:** old pricing module (old classes and the changed class), its tests, git's diff.
  - The whole-module gate's frame is every class.
  - The changed-code gate's frame is only the bulk discount class, with PIT planting bugs inside it.
- **batch-file-in-file-out:** input file, Spring Batch job (reader, processor, writer), settlement file, bank.
  - Piece tests: one line through the processor.
  - Whole-job test: the file in, then the job, then the file out, with Datafaker input or a masked real day in a temp
    folder.
- **fuzzing:** label file, then label reader.
  - Example tests: the reader, with hand-typed lines.
  - Fuzz test: the reader, with Jazzer generating lines and watching which code each reaches. Kept inputs are replayed.
- **contract-tests-between-teams:** order screen, then stock service.
  - Consumer weak test: the client, with its team's own stand-in.
  - Provider weak test: the service alone.
  - Pact consumer test: the client, with Pact's stand-in, which writes the pact.
  - Provider pact test: the real service, with the pact replayed against it.
  - The pact file sits between the two, in the package repository.
- **mutation-testing:** discount calculator and its tests. The frame is the calculator, with PIT planting bugs inside
  it. Weak and strong suites run against each one.
- **openapi-response-checks:** caller, then parcel service, with the published schema. Weak test: REST Assured to the
  service, a few fields checked. Strong test: the same, with every answer passed through the validator against the
  schema.
- **capturing-with-logbook:** caller, then customer service (servlet filter in, client hook out), then loyalty
  provider; the recording, then the approved file. The frame is the service with Logbook at both edges. The checks are
  on the recording, not on the answer.
- **database-changes-with-liquibase:** changelog, then Liquibase, then the database. Test 1: changelog to H2. Test 2:
  changelog to PostgreSQL in a container. Same changelog, two databases.
- **fake-behind-an-interface:** order placement, then the `MessageQueue` interface, then the real queue (warehouse and
  fraud check). Mock test: placement plus a mock that checks calls. Fake test: placement plus an in-memory queue that
  delivers on commit.
- **mockito-well-used:** refunds, order book, card payments interface, card provider. Weak test: everything mocked.
  Strong test: refunds with a fake order book, and one Mockito mock with a captor at card payments.
- **in-memory-databases:** invoice book, then SQL, then the database. Old test: a shared on-disk database. Strong
  test: a fresh H2 per test, with the real schema. Portable-SQL check over the schema.
- **masking-captured-data:** real day's files, then masking, then the test data; then the reports. Report tests: the
  reports on the masked data. Guard: scans every masked field. The key is kept apart.
- **finding-flaky-tests:** order desk, then background thread, then mail server (busy or quiet). Sleeping test and
  waiting test: the same frame, waiting differently at the edge.
- **property-based-testing:** bill splitter. Example tests: hand-picked bills. Property test: jetCheck-generated bills
  checked against 3 rules.
- **anti-patterns-in-existing-tests:** old shop with its old tests (compiled), then the ArchUnit rules, then the
  register. The frame is the old tests' bytecode, not the shop.
- **checking-outgoing-requests:** refund client, then payment provider. Weak test: client with WireMock answering, the
  answer checked. Strong test: the same frame, with the request WireMock received checked.
- **outside-in-http-tests:** caller, then HTTP layer, then booking rules. Inside test: the rules classes. Outside test:
  the running service over HTTP, through REST Assured.
- **slow-and-failing-dependencies:** shop's stock client, then supplier. Weak test: WireMock answers at once. Strong
  test: WireMock slow, or dropping the connection.
- **structured-output-comparison:** order summary, then JSON to the warehouse. Both tests have the summarizer as
  their frame. They differ only in how the output is compared (text against fields).
- **replacing-hard-wired-dependencies:** invoice, then the rate service. Today: the invoice is hard-wired to the live
  service, so the test can't cut it. Fixed: the invoice is given rates, so a Mockito stand-in fits.
- **real-databases-in-tests:** customer repository with its query, then the database. H2 test against PostgreSQL
  container test, with the same query and the same data.
- **embedded-jakarta-ee-tests:** checkout, then tax rates (standard and reduced), wired by CDI. By-hand test: the
  checkout given the standard rate. Container test: Weld wires the checkout from both beans.
- **feature-flags:** checkout, then OpenFeature client, then provider (a flag service in production, the in-memory
  provider in tests); old and new shipping rules. Default test: flag off only. Both-ways test: off, then on.
- **message-consumers:** till, then broker queue, then consumer, then payment book; dead-letter queue. Hand-built test:
  the consumer with a mock message. Broker test: an embedded Artemis with production's redelivery settings.
- **characterisation-tests:** statement printer, then statement text, then the approved file. The frame is the
  printer, its whole output compared.
- **architecture-rules:** web, then service, then storage layers. Unit test: the admin page's answer. Rule: the
  compiled classes' dependencies.
- **old-command-line-programs:** script, then program (environment variable, standard input, output, exit code). Piece
  tests: the line parser. Whole test: the program, with System Stubs at each edge.
- **behaviour-as-examples:** returns team's table, then refund policy. Weak test: values picked from the code. Strong
  test: one run per row of the team's table.
- **differential-testing:** old calculator and rewrite. Own tests: the rewrite against hand values. Differential
  test: both calculators asked about every weight.
- **dynamic-tests:** example files folder, then name formatter. Loop test against test factory: same frame, one test
  against one test per file.
- **nested-tests:** loan state machine. Flat tests against nested tests: same frame, grouped by state.
- **parameterised-tests:** VAT calculator. Copy-pasted tests against a table of rows: same frame.
- **junit-extensions:** receipts and trade invoice, then shop-wide settings. Hand set-up against an extension guarding
  the settings around each test.
- **junit-tags:** stock check, then warehouse (in memory, or its slow test system). Quick task against slow task,
  split by tag.
- **junit-temporary-folders:** export, then folder, then orders.csv. Fixed folder shared by tests against a fresh
  `@TempDir` per test.
- **concurrency-tests:** threads, then box office (shared field). Ordinary test: one call at a time. Threads test: two
  real threads. Lincheck: operations across interleavings, against a one-at-a-time model.
- **load-tests:** shop pages, then price service. Ordinary tests: one request at a time. Gatling simulation: 30 users
  at once, with a percentile limit.
- **generated-test-data:** order (customer, two addresses), then dispatch rates. Hand-built tests: fixed objects.
  Instancio tests: random objects, with only the relevant fields set.
- **metamorphic-tests:** basket pricing. Example tests: hand totals. Relations: pairs of baskets compared, across all
  3,125 baskets.
- **formal-verification:** binary search with its midpoint, and the JML contract. KeY proof (default int model, then
  Java's), plus a plain test for a counterexample.
- **testing-old-java-code:** none per lesson. The overview's "From small to large" slide could carry one general map:
  unit, slice, integration, outside-in and end-to-end frames over the same system.
