package io.github.fiftieshousewife.undertest.techniques.database;

import static org.assertj.core.api.Assertions.assertThat;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

/*
 * AFTER: the same test on real PostgreSQL, the database production uses, started by the test from binaries in a jar
 * and stopped afterwards. No Docker and no install. If PostgreSQL can't start, the test fails: it never skips.
 */
class RealPostgresTest {

    @Test
    void customersWhoNeverOrderedComeFirst() throws IOException, SQLException {
        try (EmbeddedPostgres postgres = EmbeddedPostgres.start()) {
            final DataSource database = postgres.getPostgresDatabase();
            final CustomerRepository customers = ThreeCustomers.in(database::getConnection);

            assertThat(customers.whoToCallFirst()).containsExactly("Bob", "Cy", "Ada");
        }
    }
}
