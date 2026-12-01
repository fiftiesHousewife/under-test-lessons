# Figures

Hand-drawn people for the black-and-white slides: five for each kind of slide, fifty in all. Each lesson's deck shows
one person for each kind, chosen from the lesson's id, so a deck always shows the same people and other lessons show
others ([the decision](../../../../docs/decisions/0043-each-lesson-shows-its-own-people-from-a-cast-of-fifty.md)).

| Figures | Slide |
|---|---|
| `explaining-1.svg` to `explaining-5.svg` | What is it? |
| `example-1.svg` to `example-5.svg` | Our example |
| `compare-1.svg` to `compare-5.svg` | What we'll compare |
| `why-1.svg` to `why-5.svg` | Why it matters |
| `how-1.svg` to `how-5.svg` | How the tool works |
| `build-1.svg` to `build-5.svg` | How we build |
| `when-1.svg` to `when-5.svg` | When to use it |
| `history-1.svg` to `history-5.svg` | Where it came from |
| `more-1.svg` to `more-5.svg` | Find out more |
| `idea-1.svg` to `idea-5.svg` | An idea the lesson needs, such as boundaries |

The first of each kind is the figure the slides had before there were five.

## The people

| Figure | Who |
|---|---|
| `explaining-1` | Short hair and glasses, explaining |
| `explaining-2` | A woman in a hijab, pointing to the side |
| `explaining-3` | An older man, balding, with glasses and a thin moustache |
| `explaining-4` | A woman with cornrows in a wheelchair, waving a hand as she explains |
| `explaining-5` | Bantu knots, explaining |
| `example-1` | Hair in a bun, holding a phone |
| `example-2` | A man in a turban with a full beard, at a laptop |
| `example-3` | Long curly locks, holding a mug |
| `example-4` | Shoulder-length hair and glasses, holding a phone |
| `example-5` | A man with a prosthetic leg, standing, drawn whole |
| `compare-1` | Straight hair over one eye, arms crossed |
| `compare-2` | A man with a full beard, arms crossed, doubtful |
| `compare-3` | A bald man with a goatee, in a turtleneck |
| `compare-4` | A wide-brimmed hat and a hoodie |
| `compare-5` | A bob and glasses, serious |
| `why-1` | Short hair, shrugging, concerned |
| `why-2` | Twists, concerned |
| `why-3` | An older woman with curly white hair and glasses |
| `why-4` | A man in a beanie with a moustache |
| `why-5` | A woman with a prosthetic leg, standing, drawn whole |
| `how-1` | Long curly hair, pointing up |
| `how-2` | Hair in a bun, explaining |
| `how-3` | Braided hair, pointing to the side |
| `how-4` | A bald man with a beard and glasses, explaining |
| `how-5` | Wavy hair and glasses, pointing up |
| `build-1` | A quiff, in a shirt |
| `build-2` | A woman in a hijab, at a laptop |
| `build-3` | A flat-top and a chin beard |
| `build-4` | Short dark hair, in a T-shirt |
| `build-5` | Shaved sides, a goatee, in a jacket |
| `when-1` | Short hair, grinning, arms crossed |
| `when-2` | An afro, in a dress |
| `when-3` | An older man with a white beard |
| `when-4` | Long hair, cheeky |
| `when-5` | A moustache, laughing |
| `history-1` | An afro and glasses, holding a mug |
| `history-2` | An older man in a turban with a white beard |
| `history-3` | Grey hair and glasses, in a blazer |
| `history-4` | An older man with glasses, in a wheelchair |
| `history-5` | A fringe and glasses, reading a phone |
| `more-1` | Twists, in a hoodie |
| `more-2` | Long wavy hair |
| `more-3` | A fringe, reading a phone |
| `more-4` | Glasses, at a laptop |
| `more-5` | A big afro |
| `idea-1` | Short hair, pointing up |
| `idea-2` | Long hair, pointing up |
| `idea-3` | Topknots and wide eyes |
| `idea-4` | A tall flat-top, pointing to the side |
| `idea-5` | A mohawk and a moustache, in a jacket |

They are made from [Open Peeps](https://www.openpeeps.com/) by Pablo Stanley, a hand-drawn illustration library
released into the public domain (CC0), using the parts in the npm package `@opeepsfun/open-peeps` (MIT licence),
rendered once to plain SVG in black ink on white: every colour is ink (`#111111`) or white. Most are drawn to the waist,
in the package's own frame (`viewBox="184 210 940 1130"`, taller where the hair needs it); the people in wheelchairs
and with prosthetic legs are drawn whole, with the head placed on the package's standing and sitting bodies. Nothing
here downloads at run time.

`./gradlew :lessons:video-tools:composePictures` writes the ink picture set, `pictures/ink/`: for every picture name a
slide can use, the picture with the first person of its kind, and a folder of the name with the picture drawn with
each person. Rerun it after changing or adding a figure (named `<kind>-<number>.svg`), or after adding a picture name
to the colour set.
