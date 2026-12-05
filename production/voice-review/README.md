# Voice review

A page for a person to hear what the lesson voice says and put it right by clicking: no phonetic symbols to read or
type. It belongs to the **production** group, with [deck-voice](../deck-voice), because it runs the lesson voice
(Kokoro); the build works without it, and nothing in a company needs it.

## Run it

```bash
./gradlew :production:voice-review:reviewVoice      # then open http://localhost:8765/
```

It needs the voice that `./gradlew :production:deck-voice:setUpLessonVoice` installs (the task sets it up first), and
runs until stopped with Ctrl+C. Choose another port with `-PvoiceReviewPort=<port>`; the decks look for 8765.

- **http://localhost:8765/** is the review set: the phrases, words and punctuation most likely to be said wrongly.
- **http://localhost:8765/lesson/&lt;id&gt;** is every sentence one lesson's deck says, under its slide's title, then its
  scenes'. Each sentence is voiced the first time it is played.
- **Edit voice** on a deck opens its lesson's page. The button shows only while the review runs on the same machine: the
  deck asks `localhost:8765/ping` and shows nothing if no answer comes within a second.

## Use it

One line a sentence, ending **✎ ▶ ✓**.

| To | Do |
|---|---|
| Hear it | **▶**, or **Space** for the current line, **N** for the next line not yet done |
| Change a word's emphasis | Click the word to open its syllables, then click a syllable: **strong** (solid underline), light (dotted), weak (grey) |
| Add a pause between words | Click the **·** between them: **‖** is a pause, a second click **‿** says them as one word, a third puts them back |
| Change a pause at punctuation | Click the **·** after it: **‖** a longer pause, **‿** no pause, then back |
| Change the words | **✎**, type, then **Enter** (or click away); **Esc** puts them back |
| Finish a line | **✓**, or **O** |

Every change is voiced and played 1.2 seconds after the last click, so quick clicks give one voice, not several over each
other; a clip still being voiced when another click comes is thrown away.

## What is saved, and where

Every click is saved as it is made, so a reload, a closed page or a restarted server loses nothing, and each line comes
back as it was left. The tick then does the rest:

| Change | When **✓** is clicked |
|---|---|
| Emphasis or a join inside the underlined phrase (review set) | A rule in [the pronunciation list](../../lessons/_shared/pronunciations.txt), under "From the voice review", or the phrase's rule replaced. It applies wherever the phrase is said. |
| Changed words, and pauses | Written into the lesson's narration, in the slide's `Say:` paragraph or the scene's line in `narration.md`, the paragraph rewrapped; a pause is `[pause 400ms]` |
| Emphasis anywhere else in a sentence | Kept in `build/voice-review/results.json`, for a person to fix: narration is plain words, so a sentence's emphasis can't be written into it, and a rule for one word would apply everywhere |

Nothing reaches the decks until they are voiced again (`./gradlew :production:deck-voice:buildLessonDeckVoice`), and
changed narration is checked as usual (`./gradlew :lessons:video-tools:checkLessonDecks`), so a batch of changes is
reviewed, then voiced once.

## Review a deck, and mark its problems

While the review runs, every deck opened on this machine, from its file or from the published site, is in review
mode: beside **Edit voice** it shows **Problem**. Watch the deck as a viewer would ([decision](../../docs/decisions/0058-problems-found-reviewing-a-deck-are-kept-in-one-list-and-checked-once-fixed.md)).

| To | Do |
|---|---|
| Mark a problem | **Problem**, or **X**: the deck pauses; type what is wrong, or nothing, then **Enter** (Shift+Enter for a new line). **Esc** keeps nothing. The deck plays on |
| Check what has been fixed | **Check fixes (n)**, where this lesson has some: it plays each fixed problem's slide and says what was wrong and what changed. **Accept** deletes it; **Still wrong** opens it again with what you type; **Later** stops checking |

Each problem is kept in [review/problems.md](../../review/problems.md), under "Open", with the lesson, the slide's
number and title, the sentence the voice was saying, and the note. To fix them, ask for "the problems in
review/problems.md", for one lesson or all; each fix moves its problem to "Fixed, to check" with a `Fix:` line saying
what changed, and decks are rebuilt, and revoiced where narration changed, before checking.

## The review set

`./gradlew :production:voice-review:buildVoiceReviewSet` builds it into `build/voice-review`, from
[review-set.txt](review-set.txt) and the decks' narration. Each phrase or word in the list is heard in one real
sentence from the decks: a short one, and one where the phrase doesn't follow "the", where there is one, so the line
tests the phrase, not the article. Two sentences each are found for kinds of punctuation and numbers (colons, lists,
years, money, versions and so on), by the patterns in [PunctuationKinds.java](production/voice-review/src/main/java/io/github/fiftieshousewife/undertest/lessons/video/PunctuationKinds.java). Building it again keeps each
line's number and sentence, so saved answers stay with their lines, and voices only the lines with no clip yet. Add a
phrase to the list and build again to hear it.

## How it works

| File | What it does |
|---|---|
| [The Java](production/voice-review/src/main/java/io/github/fiftieshousewife/undertest/lessons/video/) | Everything but the voice itself, as Java Gradle tasks ([decision](../../docs/decisions/0036-tools-are-java-gradle-tasks-and-python-only-serves-the-voice.md)): a lesson's sentences (`LessonLines`), writing a change back into its narration (`NarrationEdit`), the pronunciation list (`PronunciationList`, applying it as the decks do), a sentence split into words with the sounds the voice gives them (`Tokens`, `PhraseRules`: the list's rules, a phrase's included, and the weak articles: "the" is "thee" before a vowel), the rules a changed stress makes (`StressRules`), the saved answers (`ReviewAnswers`), and the web server on localhost (`VoiceReview`, `VoiceReviewServer`) |
| [voice_helper.py](voice_helper.py) | The only Python: the link to the Kokoro voice library, which the server starts and talks to a line at a time. It turns words into sounds and voices a piece of text, with the model loaded once; one thing is voiced at a time, and sounds are remembered once worked out |
| [page.html](page.html) | The page: words, syllables and marks to click, built from the sounds the server sends, shown as written letters |
| `ReviewSet`, [review-set.txt](review-set.txt) | The review set and its list |
| Tests | The Java's tests use a made-up lesson and a stand-in voice (`./gradlew :production:voice-review:test`); `voice_helper.py`'s use a stand-in voice (`testVoiceHelper`); both are part of `check` |

Syllables are worked out from the voice's sounds, a syllable for each vowel sound, and labelled with the written word
split the same way where the spelling allows it ("Ja·Co·Co"); where it doesn't, the labels are an even split of the
word. A pause is 0.4 seconds of silence, made as the decks make `[pause 400ms]`, so what is heard here is what the deck
will say.
