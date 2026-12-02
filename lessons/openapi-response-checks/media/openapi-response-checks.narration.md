# Narration: responses checked against the OpenAPI schema

One item per scene of [openapi-response-checks.scenes](openapi-response-checks.scenes). The intro and closing slides
have their own narration, in [openapi-response-checks.slides.md](openapi-response-checks.slides.md). Written to be
spoken.

1. Step one. Add REST Assured and Atlassian's OpenAPI request validator to the version catalogue. Jackson is there
   already. The service uses it to write its answers as JSON.
2. Step two. Jackson is an ordinary dependency, since the service's own code uses it. The tests get REST Assured, which
   sends the requests, and the validator's filter for REST Assured.
3. This is the published schema, written in YAML. Each status code links to a schema of its own. A 200, which means
   OK, gets a parcel. A 404 gets a problem. The weight must be an integer, a whole number.
   And a problem must have its error field. Neither one allows a field the schema doesn't name.
4. Here is the code under test, today's parcel service. It builds each answer as a map of fields. Look at the
   weight, on the highlighted line. It goes out as text, because the label printer wanted it that way. The schema
   says a whole number.
5. The next answer is for a parcel the service doesn't know. Its reason goes under message, not error. A tidy-up
   renamed the field. Any client that reads the error field now gets nothing.
6. These are the weak tests. The first starts the service and asks it for one parcel. It checks the 200, then the id
   and the status: the fields its author thought of. It never looks at the weight, or at its type.
7. The second asks for an unknown parcel, and checks only the 404. It never reads the answer's fields at all. So
   both tests pass against today's service.
8. Now, the strong tests. They start the same service, in the same way, as the weak tests. The highlighted first line
   loads the published schema once, into our schema check.
9. Every request goes out through one helper. It points REST Assured at the service, and adds the schema check as a
   filter. That's the only difference from the weak tests.
10. The tests themselves make the same requests, with the same checks, line for line. There are no new tests to
    write. Only the filter is new.
11. Let's open that filter. When it's made, it builds Atlassian's validator from the schema file.
12. After each request, the filter lets it go through, and keeps the answer. Then it hands the validator both the
    request and the answer, to compare with the schema.
13. When the validator finds a mismatch, the filter fails the test, and names each mismatch on its own line: the
    request, the field and the rule. The library also offers a ready-made filter for REST Assured. We wrote our own
    only to get one line for each mismatch.
14. We run both against today's service. The weak tests pass. The strong tests fail, and say exactly where. The weight
    is a string, where the schema says a whole number. The 404 answer has no error field, and a message field the
    schema doesn't have.
15. Next, the service that answers as the schema says. The weight goes out as a whole number again.
16. And the reason for an unknown parcel goes back under the error field. We run the same tests. [pause 1s] Every test
    passes. The service and its schema agree again.
