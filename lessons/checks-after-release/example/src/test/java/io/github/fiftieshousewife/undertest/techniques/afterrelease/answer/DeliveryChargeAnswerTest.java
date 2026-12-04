package io.github.fiftieshousewife.undertest.techniques.afterrelease.answer;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;

import io.github.fiftieshousewife.undertest.techniques.afterrelease.AfterRelease;
import io.github.fiftieshousewife.undertest.techniques.afterrelease.Release;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/* ANSWER: one more check after release: a small basket pays for its delivery. */
@AfterRelease
class DeliveryChargeAnswerTest {

    @RegisterExtension
    static final Release RELEASE = new Release();

    @Test
    void aSmallBasketPaysForDelivery() {
        given(RELEASE.requests())
                .queryParam("basketPence", 2000)
                .when().get("/delivery")
                .then().statusCode(200)
                .body("deliveryPence", greaterThan(0));
    }
}
