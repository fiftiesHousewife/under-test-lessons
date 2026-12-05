# Checks after release

**Check a released service as its customers see it, with a few read-only checks run against it by its address.**

Every test in the build can pass and the release still be broken: its production settings, its data or the machine it
runs on differ from the build's. A health page that answers `UP` only says the service started. Checks after release,
also called smoke tests after a deployment, ask the released service what its customers would ask, and nothing more:
a product that is always for sale has a price, the list of products isn't empty. They only read, so they are safe to
run against production after every release. Here they are JUnit tests written with
[REST Assured](https://rest-assured.io), tagged so the build's own tests leave them out, and given the release's
address when they run.

## Run the example

```bash
./gradlew :lessons:checks-after-release:afterReleaseCheck -Pcode=today   # today's release: the health check passes, the shop's checks find no prices
./gradlew :lessons:checks-after-release:afterReleaseCheck                # the release with its settings put right: every check passes
```

The example is a tea shop's web service, on the JDK's own web server
([`ShopService`](example/src/main/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/ShopService.java)),
started from a release's settings file. With no address given, the checks start the chosen release on this machine;
against a real release, give its address: `-PreleaseUrl=https://shop.example.com`.

- [Today's release settings](example/src/main/resources/release/today/shop.properties) still use the last release's
  names: the price list it names isn't there, so the shop starts with no products, and free delivery starts from 0p.
  [The fixed settings](example/src/main/resources/release/fixed/shop.properties) use this release's names.
- The build's own tests, such as
  [`ShopServiceTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/ShopServiceTest.java),
  run with the build's settings, so they pass whatever a release ships. `./gradlew :lessons:checks-after-release:test`
  runs them, and leaves out every check tagged after-release.
- [`HealthCheckTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/HealthCheckTest.java)
  is the "before": the only check after release today, which passes.
- [`ShopChecksTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/ShopChecksTest.java)
  is the "after": what a customer sees, from teas that are always for sale.
- [`Release`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/Release.java) points
  every check at the release, and gives each request five seconds;
  [`ReadOnly`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/ReadOnly.java)
  refuses any request that would write, before it is sent, which
  [`ReadOnlyTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/ReadOnlyTest.java)
  shows.

## Exercise

Today's release has a second mistake: every basket is delivered free. Add a check that finds it.

1. Add a test class beside [`ShopChecksTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/ShopChecksTest.java),
   marked `@AfterRelease`, with the `Release` extension.
2. Ask for the delivery charge of a £20 basket, `GET /delivery?basketPence=2000`, and expect `deliveryPence` above 0.
3. Compare with the answer, [`DeliveryChargeAnswerTest`](example/src/test/java/io/github/fiftieshousewife/undertest/techniques/afterrelease/answer/DeliveryChargeAnswerTest.java),
   which runs against today's release with:

```bash
./gradlew :lessons:checks-after-release:afterReleaseCheck -Pcode=answer   # today's release: 3 of 4 checks fail; the answer finds a delivery charge of 0
```

## Present it

- **Slide deck:** [open it](https://fiftieshousewife.github.io/under-test-lessons/checks-after-release.html) (its source is [`media/checks-after-release.deck.html`](media/checks-after-release.deck.html)). Arrow keys
  move between slides, N shows the speaker notes, and printing gives one slide per page.

## When to use it

- **After every release to a service people rely on,** run by the release pipeline as its last step, and failing it.
- **Only read, and only what is always true in production:** a product that is always for sale, never an exact price
  that changes, and never an order, a payment or a message.
- **Keep them few and quick,** a minute at most; the build's tests still do the thorough work before release.
- **Where the platform allows it, release to a few users first** (a canary release) and run the same checks there,
  before everyone gets it.

## On older Java

The example builds on Java 25 with current libraries
([why](../../docs/decisions/0028-examples-build-on-current-java-and-say-what-to-use-on-older-java.md)). On older Java,
the technique is the same; use the last versions of its libraries built for that Java:

| Library | On Java 8 | On Java 11 |
|---|---|---|
| JUnit | 5.14 | 5.14 |
| Jackson | 2.x (`com.fasterxml.jackson`) | 2.x (`com.fasterxml.jackson`) |
| REST Assured | 5.5 | 5.5 |

## Find out more

- [REST Assured](https://rest-assured.io) and its user guide
- [Outside-in HTTP tests](../outside-in-http-tests/README.md), for testing the service before it is released, and
  [Tags: fast tests first, slow tests apart](../junit-tags/README.md), for running tagged tests on their own
- Beyer, Jones, Petoff and Murphy, [*Site Reliability Engineering*](https://sre.google/sre-book/table-of-contents/)
  (2016), on release engineering and canary releases
- The toolkit's [post-release-checks technique](https://github.com/fiftiesHousewife/under-test/blob/main/techniques/post-release-checks/technique.yaml)
