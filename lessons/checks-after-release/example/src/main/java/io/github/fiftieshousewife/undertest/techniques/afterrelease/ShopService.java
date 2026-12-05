package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * The tea shop's web service, on the JDK's own web server, started from a release's settings. Customers read its
 * products, prices and delivery charge, and place orders:
 * <pre>
 * GET  /health                     {"status": "UP"} while the service runs
 * GET  /products                   every product
 * GET  /products/EARL-GREY         one product, or 404
 * GET  /delivery?basketPence=2000  the delivery charge for a basket
 * POST /orders                     places an order
 * </pre>
 */
public final class ShopService implements AutoCloseable {

    private static final String ERROR = "error";
    private static final Pattern PRODUCTS_PATH = Pattern.compile("^/products/?");
    private static final Pattern BASKET_QUERY = Pattern.compile("basketPence=\\d{1,9}");

    private final HttpServer server;
    private final PriceList prices;
    private final DeliveryCharge deliveryCharge;
    private final AtomicInteger orders = new AtomicInteger();

    private ShopService(final ShopSettings settings) throws IOException {
        prices = PriceList.read(settings.priceList());
        deliveryCharge = new DeliveryCharge(settings.freeDeliveryFromPence(), settings.deliveryPence());
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/health", exchange -> read(exchange, () -> Map.of("status", "UP")));
        server.createContext("/products", this::products);
        server.createContext("/delivery", this::delivery);
        server.createContext("/orders", this::order);
        server.start();
    }

    /** Starts the shop with the settings given, on a free port on this machine. */
    public static ShopService start(final ShopSettings settings) {
        try {
            return new ShopService(settings);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Where the shop answers, such as http://127.0.0.1:50123. */
    public String address() {
        return "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();
    }

    /** How many orders the shop has taken. */
    public int ordersTaken() {
        return orders.get();
    }

    private void products(final HttpExchange exchange) throws IOException {
        final String sku = PRODUCTS_PATH.matcher(exchange.getRequestURI().getPath()).replaceFirst("");
        if (sku.isEmpty()) {
            read(exchange, prices::all);
        } else {
            product(exchange, sku);
        }
    }

    private void product(final HttpExchange exchange, final String sku) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            Answers.send(exchange, 405, Map.of(ERROR, "only GET"));
            return;
        }
        final Optional<Product> product = prices.find(sku);
        if (product.isPresent()) {
            Answers.send(exchange, 200, product.get());
        } else {
            Answers.send(exchange, 404, Map.of(ERROR, "no product " + sku));
        }
    }

    private void delivery(final HttpExchange exchange) throws IOException {
        final String query = String.valueOf(exchange.getRequestURI().getQuery());
        if (!BASKET_QUERY.matcher(query).matches()) {
            Answers.send(exchange, 400, Map.of(ERROR, "basketPence is required"));
            return;
        }
        final long basket = Long.parseLong(query.substring(query.indexOf('=') + 1));
        read(exchange, () -> Map.of("basketPence", basket, "deliveryPence", deliveryCharge.forBasket(basket)));
    }

    private void order(final HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            Answers.send(exchange, 405, Map.of(ERROR, "only POST"));
            return;
        }
        Answers.send(exchange, 201, Map.of("order", orders.incrementAndGet()));
    }

    private static void read(final HttpExchange exchange, final Supplier<Object> answer)
            throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            Answers.send(exchange, 200, answer.get());
        } else {
            Answers.send(exchange, 405, Map.of(ERROR, "only GET"));
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
