package io.github.fiftieshousewife.undertest.techniques.scripts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.techniques.scripts.ScriptRunner.Run;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * BEFORE: the nightly archive run with a stand-in curl that always works. The script ends well and uploads the orders,
 * so this passes on today's script too: it never asks what the script does when the upload fails.
 */
class ArchiveOrdersWeakTest {

    @TempDir
    Path folder;

    @TempDir
    Path standInFolder;

    @Test
    void uploadsTheDaysOrders() throws IOException, InterruptedException {
        Files.writeString(folder.resolve("orders.csv"), Scripts.ORDERS);
        final StandIns standIns = new StandIns(standInFolder).working("curl");

        final Run run = new ScriptRunner(folder, standIns).run(Scripts.archiveOrders(), "orders.csv", Scripts.ARCHIVE);

        assertAll(
                () -> assertThat(run.exitCode()).as("how the script ended").isZero(),
                () -> assertThat(standIns.calls("curl")).singleElement().asString().as("the call to curl")
                        .contains("--upload-file"));
    }
}
