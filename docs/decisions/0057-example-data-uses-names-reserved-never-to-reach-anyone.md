---
status: accepted
decision-makers: Lessons maintainers
group: How lessons are built
---

# Example data uses names reserved never to reach anyone

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

The lessons' examples are full of customers: emails, phone numbers, accounts, cards. Readers copy them into their own
tests, and the masking and cleaning lessons replace real-looking data with substitutes. A made-up address on a real
domain, or a number that happens to be someone's, can send a test email or a text to a real person, and a cleaned
record that still looks real is no safer than the original. Which names and numbers may example data use?

## Decision Drivers

* No example, copied anywhere, can reach a real person
* A cleaned or masked record can't be mistaken for a real one
* The data still looks like what it stands for, so the lessons read naturally

## Considered Options

* Only names reserved never to reach anyone
* Made-up names on ordinary-looking domains
* Random strings with no shape

## Decision Outcome

Chosen: **example data uses names reserved never to reach anyone**. Email addresses use the domains set aside for
documentation and testing: `inbox.test`, `example.com`, and `example.invalid`, which is guaranteed never to resolve,
for substitutes in masked data, which the masking lesson's personal-data detector lets through while it flags any
other address.

### Consequences

* Good, because a reader can copy any example into a real system without mailing anyone.
* Good, because a substitute at `example.invalid` is plainly not a real customer.
* Bad, because a check that wants a real-looking domain must be told the reserved ones are allowed.

### Confirmation

Review keeps example data to the reserved names; the masking lesson's detector tests allow `example.invalid` and
flag every other address.

## Pros and Cons of the Options

### Made-up names on ordinary domains

* Bad, because a made-up domain may be, or become, someone's, and its mail reaches them.

### Random strings

* Bad, because data that doesn't look like what it stands for makes the lessons harder to follow, and a detector has
  nothing real to find.
