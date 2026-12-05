package io.github.fiftieshousewife.undertest.techniques.differential;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/**
 * One running build of the postage service: the JDK's own small web server, answering GET /postage?grams=N with a
 * quote. Every quote gets a new id, so two runs of the same build never give quite the same answer.
 */
public final class PostageServer implements AutoCloseable {

    private final Postage postage;
    private final HttpServer server;

    /** Starts the service on a free port on this machine, pricing parcels with this build's calculator. */
    public PostageServer(final Postage postage) {
        this.postage = postage;
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.createContext("/postage", this::quote);
        server.start();
    }

    public URI address() {
        return URI.create("http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort());
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private void quote(final HttpExchange exchange) throws IOException {
        final String quote = UUID.randomUUID().toString();
        final int grams = Integer.parseInt(exchange.getRequestURI().getQuery().replace("grams=", ""));
        try {
            final int pence = postage.pence(grams);
            send(exchange, 200, String.format(Locale.ROOT, "{\"quote\":\"%s\",\"grams\":%d,\"pence\":%d}",
                    quote, grams, pence));
        } catch (IllegalArgumentException refused) {
            send(exchange, 400, String.format(Locale.ROOT, "{\"quote\":\"%s\",\"error\":\"%s\"}",
                    quote, refused.getMessage()));
        }
    }

    private static void send(final HttpExchange exchange, final int status, final String json) throws IOException {
        final byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
