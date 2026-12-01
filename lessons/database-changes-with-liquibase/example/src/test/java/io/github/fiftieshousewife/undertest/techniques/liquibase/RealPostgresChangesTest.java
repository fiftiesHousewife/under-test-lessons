package io.github.fiftieshousewife.undertest.techniques.liquibase;

import static org.assertj.core.api.Assertions.assertThat;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

/*
 * AFTER: the same changes applied to real PostgreSQL, the database production uses, started by the test from binaries
 * in a jar. If PostgreSQL can't start, the test fails: it never skips.
 */
class RealPostgresChangesTest {

    @Test
    void everyChangeApplies() throws IOException, SQLException {
        try (EmbeddedPostgres postgres = EmbeddedPostgres.start();
             Connection connection = postgres.getPostgresDatabase().getConnection()) {
            DatabaseChanges.apply(connection, Changelogs.current());
            assertThat(connection.getMetaData().getColumns(null, null, "customers", "loyalty_level").next()).isTrue();
        }
    }
}
