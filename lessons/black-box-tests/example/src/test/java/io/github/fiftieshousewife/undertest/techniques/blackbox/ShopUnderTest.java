package io.github.fiftieshousewife.undertest.techniques.blackbox;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.fiftieshousewife.undertest.techniques.blackbox.fixed.OrderService;
import io.github.fiftieshousewife.undertest.techniques.blackbox.today.TodaysOrderService;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/*
 * The order service under a black-box test: real PostgreSQL, started by the test from binaries in a jar, and the
 * service started through its entry point from a settings file. The fix, or today's service with -Pcode=today (and
 * -Pcode=answer, with the answer).
 */
public final class ShopUnderTest {

    private ShopUnderTest() {
    }

    /** Starts a real PostgreSQL server, empty, on a free port: no Docker and no install, only the jars. */
    public static EmbeddedPostgres postgres() throws IOException {
        return EmbeddedPostgres.builder().start();
    }

    /** Writes a settings file for the test's database and the stand-in warehouse, and starts the service. */
    public static ShopApplication start(final Path folder, final EmbeddedPostgres postgres,
            final WireMockServer warehouse) throws IOException {
        final Path file = Files.writeString(folder.resolve("order-service.properties"), "port=0\n"
                + "database.url=" + address(postgres) + "\n" + "warehouse.url=" + warehouse.baseUrl() + "\n");
        // The same start the service's own main method makes, from the same kind of settings file.
        return Set.of("today", "answer").contains(System.getProperty("code"))
                ? TodaysOrderService.start(file) : OrderService.start(file);
    }

    /** Every order and its line, read straight from the service's database, one line each. */
    public static List<String> rowsWritten(final EmbeddedPostgres postgres) throws SQLException {
        final List<String> rows = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(address(postgres));
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT o.order_id, o.customer, o.reservation_id, l.sku, "
                     + "l.quantity FROM orders o JOIN order_lines l ON l.order_id = o.order_id ORDER BY 1")) {
            while (result.next()) {
                rows.add(String.join(" ", result.getString(1), result.getString(2), result.getString(3),
                        result.getString(4), result.getString(5)));
            }
        }
        return rows;
    }

    /* The database's address, with its user, as a settings file gives it. */
    private static String address(final EmbeddedPostgres postgres) {
        return postgres.getJdbcUrl("postgres", "postgres");
    }
}
