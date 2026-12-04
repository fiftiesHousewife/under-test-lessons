package io.github.fiftieshousewife.undertest.techniques.afterrelease;

/** A product the shop sells: its code, its name, and its price in pence. */
public record Product(String sku, String name, long pricePence) {
}
