package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** A release's settings, read from its settings file, release/<name>/shop.properties. */
public record ShopSettings(String priceList, long freeDeliveryFromPence, long deliveryPence) {

    /** The settings of the release named, today or fixed. */
    public static ShopSettings release(final String name) {
        final Properties file = new Properties();
        try (InputStream in = ShopSettings.class.getResourceAsStream("/release/" + name + "/shop.properties")) {
            if (in == null) {
                throw new IllegalArgumentException("No release named " + name);
            }
            file.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ShopSettings(file.getProperty("price-list", "price-list.csv"),
                Long.parseLong(file.getProperty("free-delivery-from-pence", "0")),
                Long.parseLong(file.getProperty("delivery-pence", "0")));
    }
}
