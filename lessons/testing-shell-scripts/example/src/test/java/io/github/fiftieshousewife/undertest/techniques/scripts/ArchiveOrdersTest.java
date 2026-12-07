package io.github.fiftieshousewife.undertest.techniques.scripts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.techniques.scripts.ScriptRunner.Run;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * AFTER: stand-in commands first on the script's PATH, so the test decides how curl answers. When the upload works,
 * the orders are archived and the local copies gone. When it fails, as curl does when the archive can't be reached, the
 * orders must still be there and the script must end in an error; today's script deletes them and says all went well.
 */
class ArchiveOrdersTest {

    @TempDir
    Path folder;

    @TempDir
    Path standInFolder;

    @BeforeEach
    void theDaysOrders() throws IOException {
        Files.writeString(folder.resolve("orders.csv"), Scripts.ORDERS);
    }

    private Run archive(final StandIns standIns) throws IOException, InterruptedException {
        return new ScriptRunner(folder, standIns).run(Scripts.archiveOrders(), "orders.csv", Scripts.ARCHIVE);
    }

    @Test
    void aWorkingUploadArchivesTheOrdersAndTidiesUp() throws IOException, InterruptedException {
        final StandIns standIns = new StandIns(standInFolder).working("curl");

        final Run run = archive(standIns);

        assertAll(
                () -> assertThat(run.exitCode()).as("how the script ended").isZero(),
                () -> assertThat(run.output()).as("what the script said").startsWith("archived orders.csv as orders-"),
                () -> assertThat(standIns.calls("curl")).as("calls to curl").hasSize(1),
                () -> assertThat(Files.exists(folder.resolve("orders.csv"))).as("the orders file is still there")
                        .isFalse());
    }

    @Test
    void aFailedUploadKeepsTheOrdersAndEndsInAnError() throws IOException, InterruptedException {
        final StandIns standIns = new StandIns(standInFolder)
                .failing("curl", 7, "curl: (7) Failed to connect to archive.example.com port 443");

        final Run run = archive(standIns);

        assertAll(
                () -> assertThat(Files.exists(folder.resolve("orders.csv")))
                        .as("the orders file is still there after a failed upload").isTrue(),
                () -> assertThat(run.exitCode()).as("the script ends in an error after a failed upload").isNotZero(),
                () -> assertThat(run.errors()).as("what the script says went wrong").contains("upload failed"));
    }
}
