package io.github.fiftieshousewife.undertest.techniques.differential;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/* Saved requests, read from the file beside the tests, and replayed against one running build. */
final class Replay {

    static final String REQUEST = "request";

    private static final Pattern FIELD = Pattern.compile("\"(\\w+)\":\"?([^\",}]*)");

    private Replay() {
    }

    /* Each saved request, such as "GET /postage?grams=480", leaving out the file's comment lines. */
    static List<String> savedRequests() throws IOException {
        try (InputStream file = Replay.class.getResourceAsStream("/saved-requests.http");
             BufferedReader lines = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            return lines.lines().filter(line -> line.startsWith("GET ")).toList();
        }
    }

    /* Starts this build on a free port, sends it every saved request, and stops it: one answer per request. */
    static List<Map<String, String>> against(final Postage build, final List<String> requests)
            throws IOException, InterruptedException {
        try (PostageServer server = new PostageServer(build); HttpClient http = HttpClient.newHttpClient()) {
            final List<Map<String, String>> answers = new ArrayList<>();
            for (final String request : requests) {
                answers.add(answer(http, server.address().resolve(request.substring("GET ".length())), request));
            }
            return answers;
        }
    }

    /* The answer as fields: the request it answers, its status, and each field of its JSON body. */
    private static Map<String, String> answer(final HttpClient http, final URI address, final String request)
            throws IOException, InterruptedException {
        final HttpResponse<String> response =
                http.send(HttpRequest.newBuilder(address).GET().build(), HttpResponse.BodyHandlers.ofString());
        final Map<String, String> fields = new TreeMap<>();
        fields.put(REQUEST, request);
        fields.put("status", String.valueOf(response.statusCode()));
        FIELD.matcher(response.body()).results().forEach(field -> fields.put(field.group(1), field.group(2)));
        return fields;
    }
}
