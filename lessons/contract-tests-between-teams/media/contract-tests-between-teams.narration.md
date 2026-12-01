# Narration: contract tests between teams

One item per scene of [contract-tests-between-teams.scenes](contract-tests-between-teams.scenes). The intro and closing
slides have their own narration, in [contract-tests-between-teams.slides.md](contract-tests-between-teams.slides.md).
Written to be spoken.

1. Step one. Add Pact JVM to the version catalogue. Version 4.7 runs on Java 17 or later, so it suits the lesson's Java
   25 code. Code bases still on Java 8 need the older 4.1 line.
2. Step two. Add Pact's two JUnit libraries as test dependencies. One is for the team that calls the service, the
   consumer. The other is for the team that runs it, the provider. In a company they live in two repositories. Here
   they share one lesson.
3. Here is the code under test, starting with the consumer, the order screen's client. It asks the stock service for
   the item by its code. If the service answers 404, which means not found, the shop doesn't stock the item.
4. Otherwise it reads two fields from the answer: the item's code, and the whole number called available. If either
   is missing, the client fails.
5. And the provider: today's stock service. A tidy-up renamed the field called available. Its new name is quantity in
   stock. The order screen's team never heard about it.
6. These are the order screen's weak tests. They run against a stand-in its own team wrote. It always answers with the
   same kettle, and a field called available.
7. The test asks for the kettle, and checks the client read three of them. The stand-in answers exactly what the test
   expects. So it passes, whatever the real stock service sends.
8. The stock service has weak tests of its own. This one puts three kettles on the shelves, and asks the real service
   for the kettle.
9. Then it checks two things: the status code, and the item's code. Nothing in it says which fields the order screen
   reads, so it passes after the rename too. The break would show only when the two services meet.
10. The strong tests start with the consumer. Two annotations at the top hand the test to Pact, and name the provider,
    the stock service. A third, lower down, names the consumer, the order screen.
11. Below it, the order screen's team writes down an answer it relies on, as an interaction in a pact. Given three
    kettles in stock, a request for the kettle gets 200, which means OK.
12. The body holds the item's code, and a whole number called available. The exact number doesn't matter. Its name and
    its type do.
13. Next, the test that runs the client. Pact stands in for the stock service, on a free port, with exactly the answers
    in the pact. The client asks for the kettle, and the test checks what it read. When the run ends, Pact writes the
    pact file.
14. This is the pact file, the agreement both teams check. The answer holds the field available, and a matching rule
    says it must be a whole number. Below the pact, a copy step in the build file stands in for publishing it. In a
    company, the order screen's build publishes the pact to the package repository, as a versioned artifact, numbered
    with the order screen's own version. Builds already publish their libraries there, so there is no new service to
    run. Here, a folder stands in for the package repository.
15. Over on the provider's side, the strong test names the version of the pact it checks, 1.0.0. That is how the
    provider's build pins each consumer version it supports. It reads the pact from that folder.
16. It starts the real stock service, and points Pact at it. Then the test replays each interaction in the pact
    against the service, one run for each.
17. The provider state, three kettles in stock, is the method at the bottom. It puts the kettles on the shelves first,
    so the service has something to answer with.
18. We run every test against today's stock service. Both teams' weak tests pass, and so does the order screen's pact
    test. But the stock service fails the pact, and names the field. The answer has no field called available, only
    quantity in stock.
19. Here is the fixed stock service. It keeps the field available, which the pact names, and sends the new name beside
    it, until no supported version of the order screen reads the old one. We run the same tests. [pause 1s] Every test
    passes.
