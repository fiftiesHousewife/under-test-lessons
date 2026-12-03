package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import lombok.extern.slf4j.Slf4j;

/**
 * Runs the voice review: a page to hear what the lesson voice says and change it by clicking, served on this machine
 * until stopped (production/voice-review/README.md). Its arguments are the repository's root and the port. The voice
 * itself is the Kokoro voice, set up by {@code :production:deck-voice:setUpLessonVoice}.
 */
@Slf4j
public final class VoiceReview {

    private static final int PORT = 8765;

    private VoiceReview() {
    }

    /** Serves the review: {@code VoiceReview <repository root> [port]}. */
    public static void main(final String[] args) {
        final ReviewFiles files = new ReviewFiles(Path.of(args[0]).toAbsolutePath());
        final int port = args.length > 1 ? Integer.parseInt(args[1]) : PORT;
        try {
            Files.createDirectories(files.review());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        final KokoroVoice voice = KokoroVoice.in(files.root());
        final var routes = new ReviewRoutes(files, new ReviewRoutes.KokoroParts(voice, voice), Clock.systemUTC());
        new VoiceReviewServer(files, routes).start(port);
        log.info("Voice review: http://localhost:{}/", port);
    }
}
