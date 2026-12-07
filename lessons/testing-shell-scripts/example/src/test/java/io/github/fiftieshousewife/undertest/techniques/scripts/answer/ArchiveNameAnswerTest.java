package io.github.fiftieshousewife.undertest.techniques.scripts.answer;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiftieshousewife.undertest.techniques.scripts.ScriptRunner;
import io.github.fiftieshousewife.undertest.techniques.scripts.Scripts;
import io.github.fiftieshousewife.undertest.techniques.scripts.StandIns;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * THE EXERCISE'S ANSWER: a stand-in date that answers as date does, for 4 March 2026, so the test knows what the
 * archive must be called. Run it against today's script with -Pcode=answer: today's names the archive for 3 April.
 */
class ArchiveNameAnswerTest {

    private static final String FOURTH_OF_MARCH =
            // Answers as date +FORMAT would on 4 March 2026, for the year, month and day.
            """
            format="${1#+}"
            format="${format//%Y/2026}"
            format="${format//%m/03}"
            format="${format//%d/04}"
            echo "$format"
            """;

    @TempDir
    Path folder;

    @TempDir
    Path standInFolder;

    @Test
    void theArchiveIsNamedForTheDayItHolds() throws IOException, InterruptedException {
        Files.writeString(folder.resolve("orders.csv"), Scripts.ORDERS);
        final StandIns standIns = new StandIns(standInFolder).working("curl").script("date", FOURTH_OF_MARCH);

        new ScriptRunner(folder, standIns).run(Scripts.archiveOrders(), "orders.csv", Scripts.ARCHIVE);

        assertThat(standIns.calls("curl")).singleElement().asString().as("where the archive is uploaded to")
                .endsWith("/orders-2026-03-04.csv.gz");
    }
}
