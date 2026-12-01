package io.github.fiftieshousewife.undertest.techniques.blackbox;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.response.ValidatableResponse;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * AFTER: the order service started as it ships, from a settings file, on real PostgreSQL started by the test, with
 * only the other team's warehouse stood in for by WireMock. The test checks what comes out: the answer, the call
 * and the rows. Each test gets its own fresh, empty PostgreSQL.
 */
class OrderServiceTest {

    private final WireMockServer warehouse = new WireMockServer(options().dynamicPort());
    private EmbeddedPostgres postgres;
    private ShopApplication service;

    @BeforeEach
    void start(@TempDir final Path folder) throws IOException {
        postgres = ShopUnderTest.postgres();
        warehouse.start();
        service = ShopUnderTest.start(folder, postgres, warehouse);
    }

    @AfterEach
    void stop() throws IOException {
        service.close();
        warehouse.stop();
        postgres.close();
    }

    @Test
    void anOrderIsReservedAnsweredAndKept() throws SQLException {
        warehouse.stubFor(post(urlEqualTo("/reservations"))
                .willReturn(okJson("{\"reservationId\": \"W-881\"}").withStatus(201)));
        final ValidatableResponse answer = given().port(service.port()).contentType("application/json")
                .body("{\"customer\": \"C-42\", \"sku\": \"PEN-01\", \"quantity\": 3}")
                .when().post("/orders").then();
        assertAll(
                () -> answer.statusCode(201).header("Location", "/orders/O-1001").body("orderId", equalTo("O-1001")),
                () -> warehouse.verify(postRequestedFor(urlEqualTo("/reservations"))
                        .withRequestBody(equalToJson("{\"sku\": \"PEN-01\", \"quantity\": 3}"))),
                () -> assertThat(ShopUnderTest.rowsWritten(postgres)).as("rows written")
                        .isEqualTo(List.of("O-1001 C-42 W-881 PEN-01 3")));
    }

    @Test
    void anOrderWithoutStockIsRefusedAndNothingIsWritten() throws SQLException {
        warehouse.stubFor(post(urlEqualTo("/reservations")).willReturn(aResponse().withStatus(409)));
        given().port(service.port()).contentType("application/json")
                .body("{\"customer\": \"C-42\", \"sku\": \"PEN-01\", \"quantity\": 300}")
                .when().post("/orders")
                .then().statusCode(409).body("error", equalTo("not enough stock of PEN-01"));
        assertThat(ShopUnderTest.rowsWritten(postgres)).as("rows written").isEmpty();
    }
}
