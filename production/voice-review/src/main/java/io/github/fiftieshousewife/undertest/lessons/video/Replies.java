package io.github.fiftieshousewife.undertest.lessons.video;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;

/*
 * The voice review server's replies: JSON, a page, a file from the review's folder (as Python's simple server gave
 * them: the clips, items.json), or a bare status.
 */
final class Replies {

    static final int NOT_FOUND = 404;
    static final int NOT_IMPLEMENTED = 501;
    private static final Pattern LEADING_SLASHES = Pattern.compile("^/+");
    private static final int OK = 200;
    private static final Map<String, String> TYPES = Map.of("wav", "audio/x-wav", "json", "application/json",
            "txt", "text/plain", "html", "text/html");

    private Replies() {
    }

    static void json(final HttpExchange exchange, final JsonNode body) throws IOException {
        bytes(exchange, "application/json", Json.compact(body).getBytes(StandardCharsets.UTF_8));
    }

    static void jsonOrMissing(final HttpExchange exchange, final Optional<JsonNode> body) throws IOException {
        if (body.isPresent()) {
            json(exchange, body.get());
        } else {
            status(exchange, NOT_FOUND);
        }
    }

    static void bytes(final HttpExchange exchange, final String type, final byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", type);
        exchange.sendResponseHeaders(OK, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    static void status(final HttpExchange exchange, final int code) throws IOException {
        exchange.sendResponseHeaders(code, -1);
    }

    /* The file the request names in the folder, or 404 for a file that isn't there or a path that leaves it. */
    static void file(final HttpExchange exchange, final Path folder) throws IOException {
        final Path base = folder.toAbsolutePath().normalize();
        final String path = LEADING_SLASHES.matcher(exchange.getRequestURI().getPath()).replaceFirst("");
        final Path file = base.resolve(path).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            status(exchange, NOT_FOUND);
            return;
        }
        final String name = file.toString();
        final String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        bytes(exchange, TYPES.getOrDefault(extension, "application/octet-stream"), Files.readAllBytes(file));
    }
}
