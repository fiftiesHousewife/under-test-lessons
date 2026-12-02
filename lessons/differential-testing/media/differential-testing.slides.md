# Slides: differential testing

Sources: William M. McKeeman, "Differential Testing for Software", Digital Technical Journal, volume 10, number 1,
1998.

## intro: Differential testing
- A shop rewrites its postage calculator
- The rewrite overcharges for 50 weights
- Its own tests pass
Picture: road
Say: In this lesson, we look at differential testing: giving the old code and its rewrite the same inputs, thousands of
  them, and comparing their answers. It needs no library beyond JUnit. [pause 600ms] Here is the problem. A shop
  rewrites its postage calculator. The rewrite charges too much for 50 different weights. And its own tests pass.

## intro: Our example: postage prices
- The price of posting a parcel, by weight, up to 5 kg
- An old calculator: a chain of ifs, in use for years
- A rewrite: the same prices, read from a price list
Picture: statement
Say: Our example prices parcels by weight, up to 5 kilograms. There's an old calculator, a long chain of if statements,
  in use for years. And there's a rewrite, which reads the same prices from a price list.

## intro: Why the rewrite's tests miss it
- A developer typed one row of the price list wrong
- Up to 500 g became up to 450 g
- So 451 g to 500 g costs £3.15, not £1.95
- The tests try one typical weight a row
Picture: magnifier
Say: So why do the rewrite's tests miss it? [pause 1600ms] A developer typed one row of the price list wrong. Up to
  500 grams became up to 450. So a parcel of 451 to 500 grams costs 3 pounds 15, not 1 pound 95. The rewrite's tests
  try one typical weight from each row, and none of them falls in that gap.

## intro: What the rewrite's own tests cover
- The rewrite and its price list, inside the frame
- 5 weights, with prices typed into the test
- None between 451 and 500 grams
Diagram: The rewrite's own tests
Say: Here are the rewrite's own tests. The rewrite and its price list are inside the frame. The tests try 5 weights,
  with the prices a developer typed in. None of them falls between 451 and 500 grams, so the mistake slips past them.

## intro: The fix: ask the old calculator
- Ask the old code and the new the same questions
- Every weight, from 1 gram to 5 kilograms
- The old answers are the expected ones
- Only JUnit: two versions and a loop
Picture: scales
Say: The answer is differential testing. We ask the old calculator and the rewrite the same questions, and compare their
  answers. Here, that's every weight, from 1 gram to 5 kilograms. The old calculator's answers are the prices the
  business means to charge, so there are no expected prices to type. And it needs only JUnit: two versions, and a loop.

## intro: What the differential test covers
- Both calculators, inside the frame
- Every weight, asked of each
- Any difference fails the test
Diagram: The differential test
Say: Now the differential test. Both calculators are inside its frame. It asks each one about every gram, and lists
  every stretch of weights where their prices differ. Any difference fails the test, so the gap in the price list
  can't hide.

## intro: Replaying saved requests
- A whole service: ask both builds the same requests
- Requests saved from the old service's traffic
- Replayed inside the test, against two running builds
- No real request is sent twice
Picture: files
Say: Next up, a whole service. Rather than ask about every weight, we save requests from the old service's traffic,
  and replay them inside the test. The old build and the rewrite each start up there, and answer the same saved
  requests. Nothing goes to the real service, so no real request is sent twice. [pause 600ms] That matters most for a
  request that changes data.

## intro: Noise: a second run of the old build
- Some fields change every time, like a quote's id
- So every answer differs, even when nothing is wrong
- Run the old build twice: what changes is noise
- Leave the noise out, then compare old with new
Picture: twins
Say: There's a catch. Some fields change on every answer, such as a new id for each quote. So a plain comparison
  reports every request as different, even when nothing is wrong. [pause 600ms] So we run the old build twice.
  Whatever differs between its two runs is noise. We leave the noise out, and compare the old answers with the new.
  Whatever differs then is a real difference.

Include: how-we-build

## closing: When to use differential testing
- Whenever you rewrite old code, move it to a new platform, or upgrade it
- Keep the old version running in tests until the new one agrees everywhere
- For services, replay saved requests against both builds
Picture: map
Say: When should you use differential testing? [pause 1600ms] Whenever you rewrite old code, move it to a new platform,
  or upgrade it. Keep the old version running in the tests until the new one agrees everywhere. And for whole services,
  replay saved requests against both builds, with a second run of the old one to find the noise.

## closing: Where the idea came from
- William McKeeman named it in 1998, comparing C compilers
- His paper appeared in the Digital Technical Journal
- It needs no library: two versions and a loop
Picture: book
Say: William McKeeman named differential testing in 1998, when comparing C compilers. His paper appeared in the
  Digital Technical Journal. And for code like ours, it needs no library at all: two versions, and a loop.

## closing: Find out more
- https://en.wikipedia.org/wiki/Differential_testing — differential testing, and where the idea came from
- {lessons-repo}/tree/main/lessons/differential-testing — run this lesson yourself: its test code and examples
- Exercise: check that both versions refuse the same weights; the README has the steps and the answer
Picture: globe
Say: To find out more, start with differential testing's page on Wikipedia, and where the idea came from. The links on
  screen also take you to this lesson's test code and examples, to run yourself. And try the exercise in the README:
  compare what both versions refuse, not only what they charge.
