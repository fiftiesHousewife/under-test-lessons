package io.github.fiftieshousewife.undertest.techniques.blackbox.answer;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.fiftieshousewife.undertest.techniques.blackbox.ShopApplication;
import io.github.fiftieshousewife.undertest.techniques.blackbox.ShopUnderTest;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * THE EXERCISE'S ANSWER: two customers order one after the other. Each gets its own order id, the warehouse is asked
 * twice, and both orders are kept. Run it against today's order service with -Pcode=answer.
 */
class TwoOrdersAnswerTest {

    private EmbeddedPostgres postgres;

    @TempDir
    private Path folder;

    @BeforeEach
    void startPostgres() throws IOException {
        postgres = ShopUnderTest.postgres();
    }

    @AfterEach
    void stopPostgres() throws IOException {
        postgres.close();
    }

    @Test
    void twoOrdersInARowAreBothKept() throws IOException {
        final WireMockServer warehouse = new WireMockServer(options().dynamicPort());
        warehouse.start();
        warehouse.stubFor(post(urlEqualTo("/reservations"))
                .willReturn(okJson("{\"reservationId\": \"W-881\"}").withStatus(201)));
        try (ShopApplication service = ShopUnderTest.start(folder, postgres, warehouse)) {
            placeOrders(service, List.of("C-42", "C-43"));
        } finally {
            warehouse.stop();
        }
        assertAll(
                () -> warehouse.verify(2, postRequestedFor(urlEqualTo("/reservations"))),
                () -> assertThat(ShopUnderTest.rowsWritten(postgres)).as("orders kept")
                        .containsExactly("O-1001 C-42 W-881 PEN-01 1", "O-1002 C-43 W-881 PEN-01 1"));
    }

    private static void placeOrders(final ShopApplication service, final List<String> customers) {
        for (final String customer : customers) {
            given().port(service.port()).contentType("application/json")
                    .body("{\"customer\": \"" + customer + "\", \"sku\": \"PEN-01\", \"quantity\": 1}")
                    .when().post("/orders").then().statusCode(201);
        }
    }
}
