package io.github.fiftieshousewife.undertest.techniques.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.SQLException;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

/* BEFORE: the repository on H2, a database held in memory. Quick, and not the database production uses. */
class InMemoryDatabaseTest {

    @Test
    void customersWhoNeverOrderedComeFirst() throws SQLException {
        final JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL("jdbc:h2:mem:customers;DB_CLOSE_DELAY=-1");
        final CustomerRepository customers = ThreeCustomers.in(h2::getConnection);

        assertThat(customers.whoToCallFirst()).containsExactly("Bob", "Cy", "Ada");
    }
}
