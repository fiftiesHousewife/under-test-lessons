package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/*
 * AFTER: checks after release read what a customer sees, from teas that are always for sale, and write nothing, so
 * they can run against production after every release.
 */
@AfterRelease
class ShopChecksTest {

    @RegisterExtension
    static final Release RELEASE = new Release();

    @Test
    void earlGreyIsForSaleWithAPrice() {
        given(RELEASE.requests())
                .when().get("/products/EARL-GREY")
                .then().statusCode(200)
                .body("pricePence", greaterThan(0));
    }

    @Test
    void theShopListsItsTeas() {
        given(RELEASE.requests())
                .when().get("/products")
                .then().statusCode(200)
                .body("sku", hasItems("EARL-GREY", "ASSAM"));
    }
}
