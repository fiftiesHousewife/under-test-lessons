package io.github.fiftieshousewife.undertest.techniques.afterrelease;

/** What delivery costs: a flat charge, free once the basket reaches the settings' amount. */
public record DeliveryCharge(long freeFromPence, long chargePence) {

    public long forBasket(final long basketPence) {
        return basketPence >= freeFromPence ? 0 : chargePence;
    }
}
