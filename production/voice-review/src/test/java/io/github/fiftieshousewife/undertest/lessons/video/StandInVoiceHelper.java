package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/*
 * A stand-in for voice_helper.py, run in a JVM of its own as the real helper runs in Python: it answers each request
 * line with the next answer of the scene its argument names, then stops. Being Java, it runs wherever the tests do,
 * Windows included; the answers are kept here, not passed as arguments, which Windows would quote differently.
 */
final class StandInVoiceHelper {

    static final String ANSWERS = "answers";
    static final String FAILS = "fails";
    private static final Map<String, List<String>> SCENES = Map.of(
            ANSWERS, List.of("{\"sounds\": \"ˈkɛtəl\"}", "{\"wav\": \"x.wav\"}", "{\"sounds\": \"other\"}"),
            FAILS, List.of("{\"error\": \"no voice\"}"));

    private StandInVoiceHelper() {
    }

    /*
     * The command that runs the stand-in for a scene, with the Java running the tests and only the folder this class
     * is in on its class path (it needs nothing else), so the command stays short on any system.
     */
    static List<String> command(final String scene) throws URISyntaxException {
        final Path classes = Path.of(StandInVoiceHelper.class.getProtectionDomain().getCodeSource().getLocation()
                .toURI());
        return List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", classes.toString(), StandInVoiceHelper.class.getName(), scene);
    }

    /* Answers requests as the scene named by the one argument says. */
    public static void main(final String[] scene) throws IOException {
        final List<String> answers = SCENES.get(scene[0]);
        try (BufferedReader requests = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                OutputStream replies = new FileOutputStream(FileDescriptor.out)) {
            for (final String answer : answers) {
                final String request = requests.readLine();
                if (request == null || request.isBlank()) {
                    return;
                }
                replies.write((answer + "\n").getBytes(StandardCharsets.UTF_8));
                replies.flush();
            }
        }
    }
}
