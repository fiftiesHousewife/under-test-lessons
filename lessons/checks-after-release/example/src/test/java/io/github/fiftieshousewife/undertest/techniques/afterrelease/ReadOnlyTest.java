package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* The checks' requests only read: an order is refused before it is sent, so the shop takes none. */
class ReadOnlyTest {

    @Test
    void anOrderIsRefusedBeforeItIsSent() {
        try (ShopService shop = ShopService.start(ShopSettings.release("fixed"))) {
            assertAll(
                    () -> assertThatThrownBy(() -> given(Release.requestsTo(shop.address())).body("{}")
                            .post("/orders")).hasMessage("Checks after release only read: POST /orders was not sent"),
                    () -> assertThat(shop.ordersTaken()).isZero());
        }
    }
}
