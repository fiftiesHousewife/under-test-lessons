package io.github.fiftieshousewife.undertest.techniques.scripts;

import java.nio.file.Path;
import java.util.Set;

/* The script under test, today's or the fixed one, chosen by -Pcode, and the day's orders it archives. */
public final class Scripts {

    public static final String ORDERS = """
            order,customer,pence
            1041,a.jones@inbox.test,1250
            1042,b.khan@inbox.test,830
            """;
    public static final String ARCHIVE = "https://archive.example.com/orders";

    private Scripts() {
    }

    public static Path archiveOrders() {
        final String version = Set.of("today", "answer").contains(System.getProperty("code")) ? "today" : "fixed";
        return Path.of("src/main/scripts", version, "archive-orders.sh").toAbsolutePath();
    }
}
