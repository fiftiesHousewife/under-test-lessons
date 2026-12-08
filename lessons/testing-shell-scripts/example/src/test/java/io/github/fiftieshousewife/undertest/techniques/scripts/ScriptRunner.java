package io.github.fiftieshousewife.undertest.techniques.scripts;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/*
 * Runs a bash script in a folder, with the stand-in commands first on its PATH, and keeps what it printed and how it
 * ended. On Windows it uses Git for Windows' bash, and says so if it isn't there.
 */
public final class ScriptRunner {

    private static final long SECONDS_ALLOWED = 30;

    private final Path folder;
    private final StandIns standIns;

    /* What the script printed, to its output and its error output, and its exit code: 0 if it ended well. */
    public record Run(int exitCode, String output, String errors) {
    }

    public ScriptRunner(final Path folder, final StandIns standIns) {
        this.folder = folder;
        this.standIns = standIns;
    }

    @SuppressFBWarnings(value = "COMMAND_INJECTION",
            justification = "Runs the lesson's own script, with the arguments its tests give")
    public Run run(final Path script, final String... arguments) throws IOException, InterruptedException {
        final List<String> command = new ArrayList<>(List.of(bash(), script.toString()));
        command.addAll(List.of(arguments));
        final Path output = standIns.path().resolve("script.out");
        final Path errors = standIns.path().resolve("script.err");
        final ProcessBuilder builder = new ProcessBuilder(command).directory(folder.toFile())
                .redirectOutput(output.toFile()).redirectError(errors.toFile());
        final Map<String, String> environment = builder.environment();
        final String path = pathName(environment);
        environment.put(path, standIns.path() + File.pathSeparator + environment.get(path) + gitTools());
        final Process process = builder.start();
        if (!process.waitFor(SECONDS_ALLOWED, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new AssertionError("the script ran for more than " + SECONDS_ALLOWED + " seconds");
        }
        return new Run(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8),
                Files.readString(errors, StandardCharsets.UTF_8));
    }

    // Linux and macOS have bash on the PATH. On Windows, the bash Git for Windows installs in usr\bin keeps the PATH
    // it is given; the one in bin puts Git's own folders first, ahead of the stand-ins.
    private static String bash() {
        if (File.separatorChar != '\\') {
            return "bash";
        }
        final Path gitBash = gitFolder().resolve("usr").resolve("bin").resolve("bash.exe");
        if (!Files.isExecutable(gitBash)) {
            throw new IllegalStateException("This lesson runs a bash script, and on Windows uses the bash that Git for"
                    + " Windows installs, which isn't at " + gitBash + "; install Git for Windows");
        }
        return gitBash.toString();
    }

    // On Windows, the programs the script calls, such as gzip and date, come with Git for Windows: last on the PATH.
    private static String gitTools() {
        return File.separatorChar == '\\' ? File.pathSeparator + gitFolder().resolve("usr").resolve("bin") : "";
    }

    // Windows names the variable Path, and the map ProcessBuilder gives cares about case: putting PATH there would add
    // a second variable, and bash would keep the first.
    private static String pathName(final Map<String, String> environment) {
        return environment.keySet().stream().filter("PATH"::equalsIgnoreCase).findFirst().orElse("PATH");
    }

    private static Path gitFolder() {
        return Path.of(System.getenv().getOrDefault("ProgramFiles", "C:\\Program Files"), "Git");
    }
}
