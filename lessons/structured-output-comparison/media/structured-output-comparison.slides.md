# Slides: comparing structured output

Sources: github.com/lukas-krecan/JsonUnit (Apache 2.0 licence, by Lukáš Křečan; AssertJ, Hamcrest and JUnit support in
its README); xmlunit.org (XMLUnit, for Java and .NET).

## intro: Comparing structured output
- The problem: the total is wrong, and the test passes
- The fix: compare the output as data
- The tool: JSONUnit
Picture: road
Say: Here, we look at comparing structured output, such as JSON, as data rather than as text. JSONUnit is a library that
  compares JSON field by field. We'll see a wrong total that a loose test lets through. Then JSONUnit names the field,
  and both values.

## intro: Our example: an order summary
- An order goes to the warehouse as JSON, a common text format for data
- It lists each item, its price, and how many
- It has a total, a new id, and the time it was made
Picture: basket
Say: Our example is an order summary, sent to the warehouse as JSON, a common text format for data. It lists each item,
  its price, and how many were bought. And it has a total, a new id, and the time it was made.

## intro: Why the wrong total gets through
- Today's total forgets how many of each item were bought
- The test once compared the whole text
- The id and the time differ on every run, so it always failed
- So we loosened it, to look for a few words
Picture: magnifier
Say: So how does a wrong total get through? [pause 1600ms] Today's total forgets how many of each item were bought.
  The test once compared the whole text of the summary. But the id and the time are different on every run, so it
  failed every time. So we loosened it. Now it only looks for a few words, and passes whatever the numbers are.

## intro: What the loosened test covers
- The order summary, inside the frame
- The real clock, and a new id each run
- The test only looks for three words in the text
Diagram: The loosened test
Say: Here's what the loosened test covers. The order summary is inside the frame, with the code that writes it as JSON,
  and the real clock. Everything runs. But the test only looks for three words in the text, so a wrong total passes.

## intro: JSONUnit
- A library that compares JSON as data, not as text
- Field by field, in any order, whatever the spacing
- A placeholder accepts any value, for a field that changes
- On a failure, it names the field and both values
Picture: scales
Say: JSONUnit is the library that fixes this. It compares JSON as data, not as text. It checks field by field, in any
  order, whatever the spacing. For a field that changes on every run, a placeholder accepts any value. And when a value
  differs, it names the field, and both values.

## intro: What the structured comparison covers
- The same code, inside the frame
- JSONUnit checks every field and every value
- The id and the time only have to be there
Diagram: The structured comparison
Say: Now the structured comparison. The same code is inside the frame. Only the check is different. JSONUnit checks
  every field and every value, the total included. The id and the time only have to be there.

Include: how-we-build

## closing: When to compare structure
- Whenever a test checks JSON or XML: answers from web services (API responses), messages, files for other systems
- Ignore only fields that must vary, and check they are present
- For XML, XMLUnit does the same job
Picture: map
Say: When should you compare output as data? [pause 1600ms] Whenever a test checks JSON or XML: API responses, messages,
  and files for other systems. Ignore only the fields that must vary, and still check that they are there. For XML,
  XMLUnit does the same job.

## closing: Where JSONUnit came from
- Written by Lukáš Křečan, free under the Apache licence
- Works with AssertJ, Hamcrest, and plain JUnit
- XMLUnit does the same for XML, in Java and .NET
Picture: book
Say: Lukáš Křečan wrote JSONUnit, and it's free under the Apache licence. It works with AssertJ, with Hamcrest, and with
  plain JUnit. XMLUnit does the same for XML, in both Java and .NET.

## closing: Find out more
- https://github.com/lukas-krecan/JsonUnit — JSONUnit, with examples
- https://www.xmlunit.org — XMLUnit, for XML
- {lessons-repo}/tree/main/lessons/structured-output-comparison — run this lesson yourself: its test code and examples
- Exercise: stop the clock, and check the time exactly; the README has the steps and the answer
Picture: globe
Say: To find out more, start with JSONUnit's page, full of examples, and XMLUnit's site for XML. The links on screen
  also take you to this lesson's test code and examples, to run yourself. And try the exercise in the README: stop the
  clock, and check the time exactly, so only the id needs a placeholder.
