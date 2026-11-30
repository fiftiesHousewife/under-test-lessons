# Branding the decks for your company

**Status: agreed, and built.** This page describes how a company gives every lesson deck its own look, its own words
at the start and end, and its own header and footer, and keeps them through every new release of the lessons.

## What you can change

| What | How | Where it shows |
|---|---|---|
| The look: fonts, colours, layout | your stylesheet, `theme.css` | every slide |
| The pictures | your pictures folder, found by name before the shared set | every slide with a picture |
| Header and footer | your logo and a line of text, in `branding.properties` | the top and bottom of every slide |
| Your own opening slides | `intro.md`, in the slides format every lesson uses | before every lesson's first slide |
| Your own closing slides | `closing.md`, in the same format | after every lesson's last slide |
| The voice, if you want one | a person reads a timed script; unvoiced by default | your slides, or every slide if you re-voice the decks |

The lessons' own slides, code, narration and clips stay as they are: they're the lessons, not the branding.

## One folder

Everything a company changes lives in one folder in its own copy of the repository, which the lessons never touch,
so a new release never conflicts with it:

```
branding/
  theme.css               the look
  pictures/               pictures, by the same names as the shared set, to replace any of them
  logo.svg                the logo, for the header
  branding.properties     the header and footer text, and which slides go where
  intro.md                your opening slides
  closing.md              your closing slides
  voice/                  only if you voice your own slides: their recordings
```

Every file is optional: leave out what you don't change. `branding.properties` names the rest:

```properties
header.logo=logo.svg
header.text=Acme Engineering · Testing academy
footer.text=Internal: do not share outside Acme
intro=intro.md
closing=closing.md
```

Each line may be left out: the logo is `logo.svg` unless `header.logo` names another (an `.svg`, `.png`, `.jpg`,
`.gif` or `.webp`), the slides are `intro.md` and `closing.md` unless `intro` and `closing` name others, and a header
or footer with no text and no logo isn't shown. Write the file in UTF-8.

One setting points the build at the folder, in `gradle.properties` or on the command line, as a path from the
repository's root or a full path:

```properties
lessonBranding=branding
```

The older settings still work, and a branding folder's own files take their place: `theme.css` takes the place of
`lessonSlideCss`, and `pictures/` of `lessonPictures`. Each replaces the older setting whole: a `theme.css` is used in
place of the newspaper look, not on top of it, so to keep that look and change a little, start your `theme.css` from a
copy of `lessons/_shared/slides/themes/newspaper.css`; and a `pictures/` folder is searched before the shared colour
set, so copy in the ink pictures (`lessons/_shared/slides/pictures/ink`) too if you want them. Where the folder has no
`theme.css` or no `pictures/`, the older settings are used as before. `lessonPictureFrame` still sets how pictures are
framed. With no `lessonBranding`, every deck is built exactly as it is without branding.

## The header and footer

Every slide of a branded deck shows the logo and `header.text` at its top and `footer.text` at its foot, inside the
slide, so they scale with it and print on every page. The logo is written into the deck itself, so a deck works opened
from a file, sent on its own, or published. They're styled by the shared `lessons/_shared/slides/branding.css`, which
your `theme.css` comes after, so it can move or restyle them:

```css
/* theme.css: a red footer, and a bigger logo */
.brand-footer { color: #c0392b; }
.brand-logo { height: 80px; }
```

The classes are `brand-header` (the top line), `brand-logo` (the logo), `brand-text` (the header's text) and
`brand-footer` (the bottom line). Your opening and closing slides are sections of the class `deck-slide company`, so a
stylesheet can style them apart from the lessons' own.

## Your opening and closing slides

`intro.md` and `closing.md` are written like any lesson's slides: a heading, a few points, a picture, and what the
voice says. Every slide in `intro.md` comes before the lesson's first slide, and every slide in `closing.md` after its
last, in every deck, in the order the files give them; a heading may say `intro:` or `closing:`, as a lesson's do.

```markdown
## intro: Welcome to the testing academy
- Each lesson takes about five minutes
- Run its example on your own machine afterwards
Picture: road
Say: Welcome to Acme's testing academy. Each lesson takes about five minutes, and you can run its example on your
  own machine afterwards.
```

A closing slide can link a lesson's deck as a lesson's slides do, with `- lesson: Its name (its-id)`, and a link to
the lessons' repository with `{lessons-repo}`.

They follow the same rules as the lessons' slides: the [glossary](../GLOSSARY.md), its "Writing for the voice" rules,
and the [don't-say list](../lessons/_shared/dont-say.txt). `checkLessonDecks` checks them as it checks the lessons'
slides: the don't-say list, no semicolon in what a slide says, and only links to lessons that exist. A slide with no
recording is not a mistake: the check says how many of your slides are recorded, and the rest play silent.

## The voice

Your opening and closing slides are **unvoiced by default**: a deck shows them silent, with their words in the speaker
notes (N shows them), and plays the lesson's own voice as usual. Nothing has to be recorded to brand the decks. While
the deck plays itself, a silent slide stays two and a half seconds, then the deck moves on; after a silent closing
slide, the published series carries on to the next lesson, as it does after a voiced one.

If you want a voice, for your own slides or for whole decks in your company's own voice, a person reads it
([why](decisions/0027-inside-a-company-a-person-records-the-voice.md)), from a timed script:

```bash
./gradlew :lessons:video-tools:recordingScript -Plesson=<id>         # one lesson's script, as a printable page
./gradlew :lessons:video-tools:recordingScript -Pbranding=true       # your own opening and closing slides
```

The script is written by the lessons' own tool, from your slides' words, to `build/recording-scripts/<id>.html`, or
`build/recording-scripts/branding.html` for your own slides; add `-Pmissing=true` to list only the clips not yet
recorded. Like every step that runs inside a company,
it needs only the JDK and Gradle: no ffmpeg, Python or voice engine. The recording needs only a microphone and
any app that saves `.m4a`, `.wav` or `.mp3`, which the decks play as they are: Windows' Sound Recorder saves `.m4a`,
and so does QuickTime on a Mac. The live runs play from casts that the capture step writes, so nothing in a company
ever records a terminal.

The script gives each clip the file name to save it under, how long it takes at the decks' pace ("about 12 seconds"),
the words with their pauses as directions, and how to say the names the voice list covers. Read each clip in one
take, in the same voice, microphone and room throughout; a recording kept under its file name replaces the machine
voice, and the checks report which clips each deck still lacks. Your own opening and closing slides are recorded once,
into your branding folder's `voice/`, and every deck plays the same recording. A clip is named by the slide's words,
so changing what a slide says needs a new recording, and the script gives its new name.

For example, for a folder with two opening slides and one closing slide, the script lists:

```
1. Welcome to the testing academy · save as 1fe14a005a446076.m4a · about 8 seconds
   Welcome to Acme's testing academy. Each lesson takes about five minutes, and you can run its example on your
   own machine afterwards.
2. How we work at Acme · save as b6d97f5b66711336.m4a · about 8 seconds
   At Acme, every team keeps an hour a week for pairing. (pause 1 s) Ask your team lead for a slot.
3. Thanks for watching · save as 098d93224fda6743.m4a · about 4 seconds
   Thanks for watching. Questions go to the testing guild channel.
```

## Building and publishing at scale

1. **Once:** add the branding folder to your copy of the repository, and set `lessonBranding`.
2. **Every release:** take the new release of the lessons, then rebuild every deck in your CI:
   `./gradlew :lessons:video-tools:buildLessonDecks`. The build needs only the JDK, Gradle and your Maven repository,
   as every step that runs inside a company does.
3. **Publish** the decks, with their clips, to your internal site:
   `./gradlew :lessons:video-tools:publishDecks -Pout=<folder>` gathers them as the public site has them, with the
   recordings of your own slides once, in `branding-voice/`, for every deck to play.
4. **Check** before publishing: `./gradlew :lessons:video-tools:checkLessonDecks` checks your slides as it checks the
   lessons' own: the same words and rules.

Because your folder holds only what's yours, taking a new release is a pull and a rebuild. Nothing of yours is merged
by hand.

## Many companies, or many teams

One copy of the lessons can carry several branding folders, one per team or company, each built on its own with
`-PlessonBranding=<folder>`. Their decks go to different places, from the same lessons.
