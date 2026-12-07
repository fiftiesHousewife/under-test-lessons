package io.github.fiftieshousewife.undertest.techniques.scripts;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/*
 * A folder of stand-in commands, put first on the script's PATH, so the script finds them before the real programs.
 * Each one notes how it was called, in <name>.calls beside it, and answers as the test says.
 */
public final class StandIns {

    private final Path folder;

    public StandIns(final Path folder) {
        this.folder = folder;
    }

    /* The folder to put first on the script's PATH. */
    public Path path() {
        return folder;
    }

    /* A stand-in that does its job: it notes its arguments and ends well. */
    public StandIns working(final String name) throws IOException {
        return failing(name, 0, "");
    }

    /* A stand-in that notes its arguments, says what went wrong on its error output, and ends with the exit code. */
    public StandIns failing(final String name, final int exitCode, final String says) throws IOException {
        final String complaint = says.isEmpty() ? "" : "echo '" + says + "' >&2\n";
        return script(name, complaint + "exit " + exitCode + "\n");
    }

    /* A stand-in that notes its arguments, then runs these lines of bash, which may print what the program would. */
    public StandIns script(final String name, final String lines) throws IOException {
        final Path command = folder.resolve(name);
        Files.writeString(command, "#!/usr/bin/env bash\nprintf '%s\\n' \"$*\" >> \"$(dirname \"$0\")/" + name
                + ".calls\"\n" + lines);
        if (!command.toFile().setExecutable(true)) {
            throw new IOException("can't make the stand-in " + name + " runnable");
        }
        return this;
    }

    /* The arguments of each call made to the stand-in, one line a call. */
    public List<String> calls(final String name) throws IOException {
        final Path calls = folder.resolve(name + ".calls");
        return Files.exists(calls) ? Files.readAllLines(calls) : List.of();
    }
}
