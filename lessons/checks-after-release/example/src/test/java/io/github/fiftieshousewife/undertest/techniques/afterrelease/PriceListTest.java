package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

import org.junit.jupiter.api.Test;

/* The build's own tests of the price list and the release settings files. */
class PriceListTest {

    @Test
    void readsEachTeaAndItsPrice() {
        assertThat(PriceList.read("price-list.csv").all()).extracting(Product::sku, Product::pricePence)
                .containsExactly(tuple("ASSAM", 595L),
                        tuple("EARL-GREY", 650L),
                        tuple("SENCHA", 825L));
    }

    @Test
    void aMissingPriceListLeavesNoProducts() {
        assertThat(PriceList.read("missing.csv").all()).isEmpty();
    }

    @Test
    void theFixedReleaseNamesThePriceListAndFreeDelivery() {
        assertThat(ShopSettings.release("fixed")).isEqualTo(new ShopSettings("price-list.csv", 5000, 395));
    }
}
