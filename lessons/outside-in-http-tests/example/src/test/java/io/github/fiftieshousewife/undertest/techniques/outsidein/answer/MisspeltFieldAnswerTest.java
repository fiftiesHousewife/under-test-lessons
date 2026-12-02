package io.github.fiftieshousewife.undertest.techniques.outsidein.answer;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.github.fiftieshousewife.undertest.techniques.outsidein.BookingServer;
import io.github.fiftieshousewife.undertest.techniques.outsidein.Services;
import org.junit.jupiter.api.Test;

/*
 * THE EXERCISE'S ANSWER: a caller who misspells the field, sending "night" instead of "nights", must be refused with
 * 400 Bad Request and the reason "nights is required", not told 200 OK. Run it against today's service with
 * -Pcode=answer.
 */
class MisspeltFieldAnswerTest {

    @Test
    void bookingWithAMisspeltFieldIsRefused() {
        try (BookingServer service = Services.start()) {
            given().port(service.port()).contentType("application/json").body("{\"room\": \"101\", \"night\": 2}")
                    .when().post("/bookings")
                    .then().statusCode(400)
                    .body("error", equalTo("nights is required"));
        }
    }
}
