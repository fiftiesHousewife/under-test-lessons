package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/* The build's own tests of the shop's web service, with the build's settings: they pass, whatever a release ships. */
class ShopServiceTest {

    private final ShopService shop = ShopService.start(new ShopSettings("price-list.csv", 5000, 395));

    @AfterEach
    void stop() {
        shop.close();
    }

    private RequestSpecification customer() {
        return given().baseUri(shop.address());
    }

    @Test
    void earlGreyHasItsPrice() {
        customer().when().get("/products/EARL-GREY")
                .then().statusCode(200).body("name", equalTo("Earl Grey, 250 g")).body("pricePence", equalTo(650));
    }

    @Test
    void anUnknownTeaIsNotFound() {
        customer().when().get("/products/LAPSANG").then().statusCode(404).body("error", equalTo("no product LAPSANG"));
    }

    @Test
    void aSmallBasketPaysForDeliveryAndABigOneDoesNot() {
        customer().queryParam("basketPence", 2000).when().get("/delivery").then().body("deliveryPence", equalTo(395));
        customer().queryParam("basketPence", 5000).when().get("/delivery").then().body("deliveryPence", equalTo(0));
    }

    @Test
    void aDeliveryChargeNeedsABasket() {
        customer().when().get("/delivery").then().statusCode(400);
    }

    @Test
    void anOrderIsPlaced() {
        customer().body("{}").when().post("/orders").then().statusCode(201).body("order", equalTo(1));
    }

    @Test
    void eachAddressAnswersOnlyItsOwnMethod() {
        customer().when().get("/orders").then().statusCode(405);
        customer().when().post("/health").then().statusCode(405);
        customer().when().post("/products/ASSAM").then().statusCode(405);
    }
}
