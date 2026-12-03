package io.github.fiftieshousewife.undertest.lessons.video;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/*
 * The Kokoro voice, through voice_helper.py, the only Python the review needs: started on first use, it keeps the
 * voice's model loaded and answers one JSON line with another, over its standard input and output. One thing is
 * voiced at a time (two at once on one model only slow each other), and a phrase's sounds are worked out once. If
 * the helper stops, the next request starts it again.
 */
@Slf4j
final class KokoroVoice implements Phonemizer, Speaker {

    private final List<String> command;
    private final Object lock = new Object();
    private final Map<String, String> known = new HashMap<>();
    private BufferedWriter requests;
    private BufferedReader replies;

    KokoroVoice(final List<String> command) {
        this.command = List.copyOf(command);
    }

    /* The helper as the repository sets it up: the voice's own Python, from build/voice. */
    static KokoroVoice in(final Path root) {
        return new KokoroVoice(List.of(root.resolve("build/voice/venv/bin/python").toString(),
                root.resolve("production/voice-review/voice_helper.py").toString()));
    }

    @Override
    public String phonemize(final String words) {
        synchronized (lock) {
            return known.computeIfAbsent(words, asked -> ask(Json.object().put("phonemize", asked)).get("sounds")
                    .asString());
        }
    }

    @Override
    public void speak(final String text, final boolean sounds, final Path wav) {
        synchronized (lock) {
            ask(Json.object().put("speak", text).put("sounds", sounds).put("wav", wav.toAbsolutePath().toString()));
        }
    }

    private JsonNode ask(final ObjectNode request) {
        if (requests == null) {
            start();
        }
        try {
            requests.write(Json.compact(request));
            requests.newLine();
            requests.flush();
            final String line = replies.readLine();
            if (line != null) {
                return answer(line);
            }
        } catch (IOException e) {
            log.debug("the voice helper's streams failed", e);
        }
        requests = null;
        throw new IllegalStateException("the voice stopped; see what it printed above");
    }

    private static JsonNode answer(final String line) {
        final JsonNode reply = Json.parse(line);
        if (reply.has("error")) {
            throw new IllegalStateException(reply.get("error").asString());
        }
        return reply;
    }

    @SuppressFBWarnings(value = "COMMAND_INJECTION", justification = "Runs the repository's own voice helper")
    private void start() {
        final ProcessBuilder builder = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.INHERIT);
        builder.environment().put("PYTHONIOENCODING", "utf-8");
        final Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        requests = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        replies = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
    }
}
