package io.github.fiftieshousewife.undertest.techniques.database;

import java.sql.SQLException;
import java.time.LocalDate;

/** The customers both tests start from: Ada and Cy have ordered, and Bob never has. */
public final class ThreeCustomers {

    private ThreeCustomers() {
    }

    /** Creates the customers table in the given database and adds Ada, Bob and Cy, with the query the run picks. */
    public static CustomerRepository in(final CustomerRepository.Connections database) throws SQLException {
        final CustomerRepository customers = new CustomerRepository(database, Queries.fixed());
        customers.createTable();
        customers.add("Ada", LocalDate.of(2024, 3, 1));
        customers.add("Bob", null);
        customers.add("Cy", LocalDate.of(2023, 7, 9));
        return customers;
    }
}
