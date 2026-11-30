---
status: accepted
decision-makers: Lessons maintainers
group: Videos and slides
---

# Test maps are generated from a text file, and drawn to look hand-drawn

**Decided by:** Lessons maintainers · **Status:** accepted · **Replaces:**
[Diagrams are drawn in Excalidraw and exported in the build](0031-diagrams-are-drawn-in-excalidraw.md)

## Context and Problem Statement

Many lessons contrast two tests of the same system: a unit test that builds one class with stand-ins around it, and a
test that runs much more of the system. A listener follows that contrast far better with a picture of the system and
of what each test treats as its subject. The black-box tests lesson showed it: without one, the deck never made clear
why its test is a black-box test and the unit test is not.

[Diagrams are drawn in Excalidraw and exported in the build](0031-diagrams-are-drawn-in-excalidraw.md) chose drawings
made by hand in Excalidraw, but none was ever drawn and the export was never built. With 40 lessons and more planned,
each needing the same kind of drawing, drawing each by hand would give 40 slightly different styles, and every change to
a lesson's code would mean redrawing.

## Decision Drivers

* Every lesson's diagram is drawn the same way, so a learner learns to read one once
* The source is text in git, so a change shows in a diff
* Drawing needs only the JDK, so it runs inside a company
* A rebuilt deck is identical, byte for byte
* The drawings match the hand-drawn figures the slides already use

## Considered Options

* A test map: a small text file per lesson, drawn as SVG by a Java renderer in the deck tools
* Excalidraw drawings, made by hand and exported in the build (the decision this replaces)
* Diagrams from a general text format, such as Mermaid or Graphviz

## Decision Outcome

Chosen: **a test map, generated from a text file, and drawn to look hand-drawn.**

* **One kind of diagram.** A test map shows a system's parts (the caller, the application's main classes, its
  database, the services, files or clock it uses), arrows for calls, and for each test the lesson contrasts, a frame
  around what that test treats as its subject. Real code is drawn in solid boxes; stand-ins (WireMock, H2, a mock, a
  list, a fake) are dashed, at the edge where they replace the real part. Every map has the same key under it.
* **The source** is `lessons/<id>/media/<id>.map`: a title (`map <title>`), parts (`<kind> <id> "<name>" ["<note>"]`,
  the kinds being caller, code, store, external, file and clock), arrows (`arrow <from> -> <to>`), and views. A view
  (`view <name>`) has a caption, stand-ins (`stand-in <id> "<name>" ["<note>"] for <ids>`), one frame
  (`frame "<test's name>" <ids>`) and notes under parts (`note <id> "<words>"`). The header of
  [the black-box tests map](../../lessons/black-box-tests/media/black-box-tests.map) describes each line.
* **On a slide,** `Diagram: <view name>` takes the place of `Picture:`. The slide stacks its title and points above the
  map, styled by `lessons/_shared/slides/maps.css`, which only decks with a map include, so every other deck is
  unchanged. `checkLessonDecks` fails a map file it can't read, and a `Diagram:` line naming a view the map doesn't have.
* **Layout** is deterministic: parts stand in columns by how many calls they are from a caller; a stand-in takes the
  place of the first part it replaces; empty columns close up; each column is centred. Maps keep their own size, so
  every map is drawn at the same scale.
* **Generated, but hand-drawn in look.** The renderer, in the deck tools' `maps` package, writes the SVG paths itself,
  after rough.js, the library behind Excalidraw: each line is a curve through slightly moved points, drawn twice so it
  looks pencilled; box corners overshoot; arrowheads are two short strokes; a frame is a loose rounded outline over
  light hatching. The wobble comes from a fixed seed for each element (its map's title and its own name), so a rebuilt
  deck is identical. rough.js itself isn't used: it isn't on Maven Central, and decks must need no script to draw.
* **Ink and type** match the slides' figures: lines in the slide's text colour (the newspaper look's near-black), on
  paper fills, and labels in a plain sans-serif font, as
  [Diagrams are drawn in Excalidraw](0031-diagrams-are-drawn-in-excalidraw.md) asked, rather than Excalidraw's
  handwriting.

### Consequences

* Good, because a lesson gets a diagram by writing a few lines, and a change of code is a change of a line.
* Good, because every map reads the same way, in the same hand.
* Good, because nothing new runs: the renderer is part of the deck tools, inside a company too.
* Bad, because the layout is simple: a system with crossing calls, or more than a handful of parts in a column, won't
  lay out well. Such a lesson needs two smaller maps, or a change to the renderer.
* Neutral, because the hand-drawn look is an imitation: if it reads badly, the source format still stands, and only the
  drawing changes.

### Confirmation

Unit tests of the map reader, layout and SVG; with no `Diagram:` line in a deck, every deck builds byte-identical to
before the change (checked on all of them when maps were added); `checkLessonDecks` reads every lesson's map.

## Pros and Cons of the Options

### Excalidraw drawings, made by hand

* Good, because any picture can be drawn.
* Bad, because each drawing differs a little, a change of code means redrawing, and the export was never built.

### Mermaid or Graphviz

* Good, because they are text.
* Bad, because they need JavaScript or a native program to draw, their look doesn't match the figures, and they have
  no idea of a test's frame or a stand-in.
