package io.github.fiftieshousewife.undertest.techniques.testdata;

/** The shop's delivery rates, in Australian cents: A$9.95 within Australia, free from A$100, A$29.95 abroad. */
public final class DeliveryRates {

    public static final long DOMESTIC = 995;
    public static final long FREE_FROM = 10_000;
    public static final long OVERSEAS = 2_995;

    private DeliveryRates() {
    }

    /** What delivery to the country costs, for goods of the subtotal. */
    public static long charge(final String country, final long subtotal) {
        if (!"Australia".equals(country)) {
            return OVERSEAS;
        }
        return subtotal >= FREE_FROM ? 0 : DOMESTIC;
    }
}
