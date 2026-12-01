# Slides: responses checked against the OpenAPI schema

Sources: openapis.org, its About page and FAQ (the OpenAPI Specification is based on the Swagger 2.0 specification,
donated by SmartBear Software in 2015; the OpenAPI Initiative was announced in November 2015 as an open source project
under the Linux Foundation); github.com/atlassian/openapi-request-validator, its README and its features and OpenAPI 3
pages (formerly swagger-request-validator, renamed at version 3.0.0; Apache 2.0 licence, copyright 2016 Atlassian and
others; validates requests and responses against Swagger 2 and OpenAPI 3 schemas, YAML or JSON; adapters for REST
Assured, WireMock, Spring MockMvc and Pact; full support for OpenAPI 3.0, partial for 3.1); its pom on Maven Central
(com.atlassian.oai, built for Java 21, inception year 2016); asyncapi.com (the AsyncAPI schema describes an
application's messages and channels, a contract between senders and receivers; the AsyncAPI Initiative is under the
Linux Foundation); docs.pact.io (Pact needs the provider team to verify, and doesn't suit an outside supplier's API);
rest-assured.io and its usage guide (a Java library for testing REST services from outside; filters get each request
and response); the OpenAPI Specification 3.0 (paths, responses by status code, and schemas of their fields).

## intro: Checking answers against OpenAPI
- A parcel service publishes a schema of its answers
- Its answers drift away from it
- Every test still passes
Picture: road
Say: A service's published OpenAPI schema says what its answers look like, and here we check every answer against it.
  We'll do it with two libraries, REST Assured and Atlassian's OpenAPI validator. [pause 600ms] Here is the problem. A
  parcel tracking service publishes a schema of its answers. Its answers drift away from it. And every test still
  passes.

## intro: Our example: a parcel tracking service
- Callers ask where a parcel is, by its id
- The answer has the id, a status and the weight in grams, as a whole number
- An unknown id gets 404, with the reason in a field called error
Picture: basket
Say: Our example is a parcel tracking service. Callers ask where a parcel is, by its id. The answer has the parcel's id,
  its status, and its weight in grams, as a whole number. And when no parcel has that id, the service responds with
  404, which means not found. The reason goes in a field called error. The service describes all of this in a
  published schema.

## intro: OpenAPI
- A standard way to describe a web service
- Its schema is a published file, often in YAML
- Every path, status code and field, with its type
- Other teams build against it, not against the code
Picture: files
Say: OpenAPI is a standard way to describe a web service. Its schema is a published file, often written in YAML. It
  lists every path the service answers, every status code, and every field, with its type. Other teams build their
  code against that file, not against the service's code.

## intro: Why the tests miss it
- Today's service sends the weight as text
- A tidy-up renamed the error field
- The schema stayed the same
- The tests check only the fields they know
Picture: magnifier
Say: So why do the tests miss it? [pause 1600ms] Today's service sends the weight as text, because a label printer
  wanted it that way. A tidy-up renamed the error field to message. The schema stayed the same, so every team that
  reads the weight as a number, or looks for the error field, now breaks. And the tests check only the status code,
  and the fields their author thought of.

## intro: REST Assured
- A library for testing web services from outside
- A test sends a real request, then checks the answer
- Filters get every request and answer as they pass
- lesson: Outside-in HTTP tests (outside-in-http-tests)
Picture: plug
Say: REST Assured is a library for testing web services from outside. A test sends a real request to the running
  service, then checks the answer: its status code, and its fields. REST Assured also takes filters, code that gets
  every request and answer as they pass. The lesson on outside-in HTTP tests shows it in more depth.

## intro: What the weak tests cover
- The running service, inside the frame
- REST Assured checks a few fields
- Nothing reads the schema
Diagram: The weak tests
Say: Here are the weak tests. The running service is inside their frame. REST Assured asks it for a parcel, then checks
  the status code and a few fields. Nothing compares the answer with the schema, so a field of the wrong type passes.

## intro: Atlassian's OpenAPI validator
- A library that checks requests and answers against a schema
- It reads the OpenAPI file itself
- It names each field that breaks a rule
- It plugs into REST Assured as a filter
Picture: checklist
Say: Atlassian's OpenAPI validator is a library that checks requests and answers against a schema. It reads the OpenAPI
  file itself, and names each field that breaks a rule. It used to be called the Swagger request validator. And it
  plugs into REST Assured as a filter, so the tests you have check every answer they get.

## intro: What the strong tests cover
- The same service, inside the frame
- The same requests, through a filter
- Every answer checked against the schema
Picture: checklist
Say: Now the strong tests. Their frame is the same as the weak tests': the running service. Only the check differs. They make the same requests, through a filter. The
  validator checks every answer against the published schema. So the weight sent as text, and the renamed field, fail
  the tests.

Include: how-we-build

## closing: When to check against the schema
- For every service with a published OpenAPI schema, before other teams rely on it
- Add the filter to the tests you have, and it checks every answer they get
- Where the other team won't run contract tests, or the caller is outside the company
Picture: map
Say: When should you check against the schema? [pause 1600ms] For every service that publishes an OpenAPI schema, before
  other teams rely on it. Add the filter to the tests you already have, and it checks every answer they get. It is most
  useful where contract tests can't reach: where the other team won't run them, or the caller is outside the company.

## closing: Messages have schemas too
- AsyncAPI describes the messages a system sends and receives, as OpenAPI does for web requests
- Its schema lists each channel and the fields of each message
- The same idea applies: check every message your tests receive against it
Picture: queue
Say: Messages have schemas too. AsyncAPI describes the messages a system sends and receives, as OpenAPI does for web
  requests. Its schema lists each channel, and the fields of each message. And the same idea applies: check every
  message your tests receive against the schema.

## closing: Where it came from
- OpenAPI began as the Swagger specification, given to the Linux Foundation's OpenAPI Initiative in 2015
- Atlassian's validator was first called the Swagger request validator, and is free under the Apache licence
- It also checks WireMock stand-ins and Pact tests against the same schema
Picture: book
Say: OpenAPI began as the Swagger specification. SmartBear gave it to the OpenAPI Initiative, under the Linux
  Foundation, in 2015. Atlassian's validator was first called the Swagger request validator, and is free under the
  Apache licence. It can also check WireMock stand-ins and Pact tests against the same schema.

## closing: Find out more
- https://www.openapis.org — the OpenAPI Initiative and the specification
- https://github.com/atlassian/openapi-request-validator — the validator, with its REST Assured filter
- https://www.asyncapi.com — AsyncAPI, for messages
- {lessons-repo}/tree/main/lessons/openapi-response-checks — run this lesson yourself: its test code and examples
- Exercise: a parcel marked LOST, a status the schema doesn't allow, must fail the check; the README has the steps
Picture: globe
Say: To find out more, start with the OpenAPI Initiative's site, and the validator's own pages. The links on screen also
  take you to AsyncAPI, and to this lesson's test code and examples, to run yourself. And try the exercise in the
  README: give a parcel the status lost, which isn't one of the 4 statuses the schema allows, and show that the check
  refuses it.
