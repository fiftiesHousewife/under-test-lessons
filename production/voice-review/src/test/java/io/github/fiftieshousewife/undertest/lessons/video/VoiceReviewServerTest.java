package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VoiceReviewServerTest {

    private static final Clock FIXED = Clock.fixed(Instant.ofEpochMilli(1234), ZoneOffset.UTC);

    @TempDir
    Path root;

    private ReviewFiles files;
    private HttpServer server;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void start() throws IOException {
        files = DemoLesson.in(root);
        Files.createDirectories(root.resolve("production/voice-review"));
        Files.writeString(files.page(), "<!doctype html><title>Voice review</title>");
        final var voice = new ReviewRoutes.KokoroParts(DemoLesson.FAKE, DemoLesson.SILENCE);
        server = new VoiceReviewServer(files, new ReviewRoutes(files, voice, FIXED)).start(0);
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void servesThePageEveryLessonsPageAndThePing() throws IOException, InterruptedException {
        final var page = get("/");
        final var lessonPage = get("/lesson/demo");

        assertAll(
                () -> assertThat(page.body()).contains("Voice review"),
                () -> assertThat(page.headers().firstValue("Content-Type")).hasValue("text/html; charset=utf-8"),
                () -> assertThat(page.headers().firstValue("Access-Control-Allow-Private-Network")).hasValue("true"),
                () -> assertThat(page.headers().firstValue("Cache-Control")).hasValue("no-store"),
                () -> assertThat(lessonPage.body()).isEqualTo(page.body()),
                () -> assertThat(get("/ping").body()).isEqualTo("{\"voiceReview\":true}"));
    }

    @Test
    void servesTheReviewSetALessonsLinesAndTheClips() throws IOException, InterruptedException {
        final String before = get("/items").body();
        Files.writeString(files.items(), "[{\"id\": 1}]");
        Files.writeString(files.review().resolve("001.wav"), "RIFF");

        assertAll(
                () -> assertThat(before).isEqualTo("[]"),
                () -> assertThat(get("/items").body()).isEqualTo("[{\"id\":1}]"),
                () -> assertThat(get("/items/demo").body()).startsWith("[{\"id\":\"demo:")
                        .contains("\"group\":\"Our example\",\"phrase\":\"\","
                                + "\"sentence\":\"Our example is a small shop.\""),
                () -> assertThat(get("/items/Demo").statusCode()).isEqualTo(404),
                () -> assertThat(get("/items/missing").statusCode()).isEqualTo(404),
                () -> assertThat(get("/001.wav").headers().firstValue("Content-Type")).hasValue("audio/x-wav"),
                () -> assertThat(get("/002.wav").statusCode()).isEqualTo(404),
                () -> assertThat(get("/../../lessons/_shared/pronunciations.txt").statusCode()).isEqualTo(404));
    }

    @Test
    void answersAPreflightAndRefusesOtherMethods() throws IOException, InterruptedException {
        final var preflight = send(HttpRequest.newBuilder(uri("/save")).method("OPTIONS",
                HttpRequest.BodyPublishers.noBody()));
        final var put = send(HttpRequest.newBuilder(uri("/save")).PUT(HttpRequest.BodyPublishers.noBody()));

        assertAll(
                () -> assertThat(preflight.statusCode()).isEqualTo(204),
                () -> assertThat(preflight.headers().firstValue("Access-Control-Allow-Origin")).hasValue("*"),
                () -> assertThat(preflight.headers().firstValue("Access-Control-Allow-Headers"))
                        .hasValue("Content-Type"),
                () -> assertThat(put.statusCode()).isEqualTo(501));
    }

    @Test
    void givesASentencesWordsWithTheirSounds() throws IOException, InterruptedException {
        assertAll(
                () -> assertThat(post("/sentence", "{\"sentence\": \"A kettle.\"}")).isEqualTo(
                        "{\"tokens\":[{\"word\":\"A\",\"sounds\":\"ɐ\"},{\"word\":\"kettle\",\"sounds\":\"ˈkettle\"},"
                                + "{\"punct\":\".\"}]}"),
                () -> assertThat(post("/sentences", "{\"sentences\": [\"PIT.\", \"Go\"]}")).isEqualTo(
                        "{\"tokens\":[[{\"word\":\"PIT\",\"sounds\":\"ˈpit\"},{\"punct\":\".\"}],"
                                + "[{\"word\":\"Go\",\"sounds\":\"ˈgo\"}]]}"));
    }

    @Test
    void voicesAClipToTry() throws IOException, InterruptedException {
        final String reply = post("/try", "{\"id\": \"demo:abc\", \"raw\": \"/kˈɛtəl ‖ nˈɛt/\"}");

        assertAll(
                () -> assertThat(reply).isEqualTo("{\"url\":\"try-demo-abc-1234.wav\"}"),
                () -> assertThat(WavFile.read(files.review().resolve("try-demo-abc-1234.wav")).seconds())
                        .isEqualTo(0.42),
                () -> assertThat(post("/try", "{\"id\": 3, \"sentence\": \"PIT\"}")).isEqualTo(
                        "{\"url\":\"try-3-1234.wav\"}"));
    }

    @Test
    void sendsAnErrorToThePageAndAnUnknownRouteIsMissing() throws IOException, InterruptedException {
        final var unknown = send(HttpRequest.newBuilder(uri("/sentence?x=1"))
                .POST(HttpRequest.BodyPublishers.ofString("{}")));

        assertAll(
                () -> assertThat(post("/try", "{\"id\": 1, \"raw\": \"‖\"}"))
                        .isEqualTo("{\"error\":\"there is nothing to voice\"}"),
                () -> assertThat(unknown.statusCode()).isEqualTo(404),
                () -> assertThat(post("/results", "")).isEqualTo("{}"));
    }

    @Test
    void keepsAProblemADeckFindsInTheReposList() throws IOException, InterruptedException {
        post("/problem", "{\"lesson\": \"demo\", \"slide\": 2, \"title\": \"Hi\", \"note\": \"Slow.\"}");
        assertThat(files.problems()).content().contains("### demo, slide 2: Hi\nNote: Slow.\n");
    }

    private HttpResponse<String> get(final String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(uri(path)).GET());
    }

    private String post(final String path, final String body) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(uri(path)).POST(HttpRequest.BodyPublishers.ofString(body))).body();
    }

    private HttpResponse<String> send(final HttpRequest.Builder request) throws IOException, InterruptedException {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(final String path) {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + path);
    }
}
