---
status: accepted
decision-makers: Lessons maintainers
group: Using the lessons in a company
---

# A company brands every deck from one folder

**Decided by:** Lessons maintainers · **Status:** accepted

## Context and Problem Statement

A company that adopts the lessons wants every deck in its own look, with its logo, a line such as "Internal: do not
share", and its own words before the first slide and after the last
([Every lesson works inside a company](0021-every-lesson-works-inside-a-company.md)). Each new release of the lessons
changes their slides, narration and decks. If a company brands them by editing those files, every release conflicts
with its changes, and it stops taking releases. How does a company brand the decks and still take every release?

## Decision Drivers

* A company's branding survives every new release without a conflict
* The lessons' own slides, code, narration and clips stay as they are
* With no branding, every deck and the published site are exactly what they were

## Considered Options

* One folder of the company's own, named by one setting, which every deck takes its branding from
* Editing the stylesheet, pictures and slides in place
* A copy of each deck, branded by hand

## Decision Outcome

Chosen: **a company brands every deck from one folder**, named by `lessonBranding` in `gradle.properties` or on the
command line. Every file in it is optional: `theme.css` for the look, `pictures/` searched before the shared set,
`logo.svg` and `branding.properties` for the header and footer, and `intro.md` and `closing.md` for its own opening
and closing slides, in the lessons' slides format. The lessons never touch the folder. The company's own slides play
silent unless a person records them, from the script `recordingScript -Pbranding=true` writes
([Inside a company, a person records the voice](0027-inside-a-company-a-person-records-the-voice.md)). With no folder
set, every deck and the published site are byte-identical to an unbranded build. [The branding
guide](../branding-the-decks.md) says how.

### Consequences

* Good, because a new release of the lessons never conflicts with a company's branding.
* Good, because the deck checks apply to the company's slides as to the lessons'.
* Bad, because a `theme.css` replaces the newspaper look whole, so a company changing a little starts from a copy of it.
* Bad, because the company's slides are silent until someone records them.

### Confirmation

The deck tools' tests (`CompanyDeckTest`, `BrandedSiteTest`) build branded decks and a branded site; CI rebuilds every
deck with no folder set and fails if one differs from the committed deck, so branding can't change an unbranded one.

## Pros and Cons of the Options

### Editing in place

* Bad, because every release conflicts with the company's edits.

### Branded copies by hand

* Bad, because every deck must be branded again after every release.
