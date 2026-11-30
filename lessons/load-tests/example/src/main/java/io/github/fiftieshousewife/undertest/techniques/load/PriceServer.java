package io.github.fiftieshousewife.undertest.techniques.load;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The shop's price service: the JDK's own small web server, answering GET /prices/{product} on 50 worker threads. */
public final class PriceServer implements AutoCloseable {

    public static final int WORKER_THREADS = 50;

    private final HttpServer server;
    private final ExecutorService workers = Executors.newFixedThreadPool(WORKER_THREADS);

    /** Starts the service on a free port on this machine, with the handler that answers each request. */
    public PriceServer(final HttpHandler prices) {
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            workers.shutdown();
            throw new UncheckedIOException(e);
        }
        server.setExecutor(workers);
        server.createContext("/prices/", prices);
        server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        workers.shutdownNow();
    }
}
