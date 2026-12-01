# Narration: responses checked against the OpenAPI schema

One item per scene of [openapi-response-checks.scenes](openapi-response-checks.scenes). The intro and closing slides
have their own narration, in [openapi-response-checks.slides.md](openapi-response-checks.slides.md). Written to be
spoken.

1. Step one. Add REST Assured and Atlassian's OpenAPI request validator to the version catalogue. Jackson is there
   already. The service uses it to write its answers as JSON.
2. Step two. Jackson is an ordinary dependency, since the service's own code uses it. The tests get REST Assured, which
   sends the requests, and the validator's filter for REST Assured.
3. This is the published schema, written in YAML. Each status code links to a schema of its own. A 200, which means
   OK, gets a parcel. A 404 gets a problem. The weight must be an integer, a whole number. And a problem must have its
   error field.
4. Here is the code under test, today's parcel service. Look at the weight. It goes out as text. And the answer for an
   unknown parcel puts its reason under message, not error.
5. These are the weak tests. They check the status code, the id and the status: the fields their author thought of.
   They pass, but they never look at the weight's type, or at the fields of the 404 answer.
6. Now, the strong tests. They make the same requests, with the same checks, and add one filter to REST Assured. There
   are no new tests to write.
7. Here is that filter. It builds Atlassian's validator from the schema file. Then, after each request, it hands the
   validator the request and the answer, and names each mismatch on its own line. The library also offers a ready-made
   filter for REST Assured. We wrote our own only to get one line for each mismatch.
8. We run both against today's service. The weak tests pass. The strong tests fail, and say exactly where. The weight
   is a string, where the schema says a whole number. The 404 answer has no error field, and a message field the
   schema doesn't have.
9. Now the service that answers as the schema says. We run the same tests. [pause 1s] Every test passes. The service
   and its schema agree again.
