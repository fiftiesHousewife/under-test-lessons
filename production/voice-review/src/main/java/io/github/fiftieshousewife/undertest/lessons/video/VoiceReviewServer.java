package io.github.fiftieshousewife.undertest.lessons.video;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.Executors;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/*
 * The voice review's web server, on this machine only: the page, the review set's and a lesson's lines, the words of a
 * sentence with their sounds, a clip voiced to try, the answers saved, the problems a deck in review mode finds, and
 * the clips themselves from the review's folder. Every answer allows a published deck (https) to ask whether the
 * review runs here, Chrome's private network check included, and is never cached. An error in a POST goes to the
 * page as {"error": ...}, and serving goes on.
 */
final class VoiceReviewServer implements HttpHandler {

    private static final int NO_CONTENT = 204;

    private final ReviewFiles files;
    private final ReviewRoutes routes;

    VoiceReviewServer(final ReviewFiles files, final ReviewRoutes routes) {
        this.files = files;
        this.routes = routes;
    }

    /* Starts serving on 127.0.0.1 at the port (0 for any free one); returns the running server. */
    HttpServer start(final int port) {
        try {
            final HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
            server.createContext("/", this);
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void handle(final HttpExchange exchange) throws IOException {
        try (exchange) {
            final var headers = exchange.getResponseHeaders();
            headers.add("Access-Control-Allow-Origin", "*");
            headers.add("Access-Control-Allow-Private-Network", "true");
            headers.add("Access-Control-Allow-Headers", "Content-Type");
            headers.add("Cache-Control", "no-store");
            switch (exchange.getRequestMethod()) {
                case "OPTIONS" -> exchange.sendResponseHeaders(NO_CONTENT, -1);
                case "GET" -> get(exchange);
                case "POST" -> post(exchange);
                default -> Replies.status(exchange, Replies.NOT_IMPLEMENTED);
            }
        }
    }

    private void get(final HttpExchange exchange) throws IOException {
        final String path = exchange.getRequestURI().getRawPath();
        if ("/".equals(path) || path.startsWith("/lesson/")) {
            Replies.bytes(exchange, "text/html; charset=utf-8", ReviewText.read(files.page())
                    .getBytes(StandardCharsets.UTF_8));
        } else if (path.startsWith("/items/")) {
            final Optional<JsonNode> lesson = routes.lesson(path.substring("/items/".length()));
            Replies.jsonOrMissing(exchange, lesson);
        } else {
            jsonOrFile(exchange, path);
        }
    }

    /* The ping, the review set, or a file from the review's folder. */
    private void jsonOrFile(final HttpExchange exchange, final String path) throws IOException {
        if ("/ping".equals(path)) {
            Replies.json(exchange, Json.object().put("voiceReview", true));
        } else if ("/items".equals(path)) {
            Replies.json(exchange, routes.reviewSet());
        } else {
            Replies.file(exchange, files.review());
        }
    }

    private void post(final HttpExchange exchange) throws IOException {
        final String query = exchange.getRequestURI().getRawQuery();
        final String path = exchange.getRequestURI().getRawPath() + (query == null ? "" : "?" + query);
        JsonNode answer;
        try {
            final String sent = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            final Optional<JsonNode> found = routes.post(path, (ObjectNode) Json.parse(sent.isEmpty() ? "{}" : sent));
            if (found.isEmpty()) {
                Replies.status(exchange, Replies.NOT_FOUND);
                return;
            }
            answer = found.get();
        } catch (RuntimeException e) {
            answer = Json.object().put("error", String.valueOf(e.getMessage()));
        }
        Replies.json(exchange, answer);
    }
}
