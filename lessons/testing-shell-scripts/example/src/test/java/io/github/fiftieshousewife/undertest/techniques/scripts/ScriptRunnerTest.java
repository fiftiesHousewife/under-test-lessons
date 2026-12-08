package io.github.fiftieshousewife.undertest.techniques.scripts;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiftieshousewife.undertest.techniques.scripts.ScriptRunner.Run;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* The runner's one job: a script that calls curl gets the stand-in, on every system, Windows with Git Bash included. */
class ScriptRunnerTest {

    private static final String CALLS_CURL =
            // Says which curl bash finds, and the PATH it looked in, then calls curl.
            """
            type -a curl
            echo "PATH=$PATH"
            curl --version
            """;

    @TempDir
    Path folder;

    @TempDir
    Path standInFolder;

    @Test
    void aScriptCallingCurlGetsTheStandIn() throws IOException, InterruptedException {
        final Path script = folder.resolve("calls-curl.sh");
        Files.writeString(script, CALLS_CURL);
        final StandIns standIns = new StandIns(standInFolder).working("curl");

        final Run run = new ScriptRunner(folder, standIns).run(script);

        assertThat(standIns.calls("curl"))
                .as("calls the stand-in curl got; the script said %s, and on its errors %s, ending with %d",
                        run.output(), run.errors(), run.exitCode())
                .containsExactly("--version");
    }
}
