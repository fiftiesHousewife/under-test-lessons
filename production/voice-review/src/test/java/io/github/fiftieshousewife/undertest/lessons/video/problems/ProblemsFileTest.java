package io.github.fiftieshousewife.undertest.lessons.video.problems;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

/* review/problems.md reads back as it was written, and a line it can't place stops the reading. */
class ProblemsFileTest {

    @Test
    void readsBackWhatItWrites() {
        final Problem untitled = new Problem(new Place("demo", 2, ""), "", "");
        final Problem said = new Problem(new Place("demo", 1, "Hello: again"), "Hi there.", "Slow.");
        final Problems problems = new Problems(List.of(untitled), List.of(new Fixed(said, "Faster now.")));

        assertThat(ProblemsFile.read(ProblemsFile.text(problems))).isEqualTo(problems);
    }

    @Test
    void aLineItCannotPlaceStopsTheReading() {
        assertThatThrownBy(() -> ProblemsFile.read("## Open\n\n### demo, slide 1: Hi\nNote: x\nfree words\n"))
                .hasMessageContaining("line 5 is not a Note, Said or Fix line: free words");
    }
}
