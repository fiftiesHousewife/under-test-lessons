package io.github.fiftieshousewife.undertest.lessons.video.maps;

/*
 * The small random wobble that makes a line look drawn by hand, from a fixed seed: the same element of the same map
 * always wobbles the same way, so a rebuilt deck is identical. A plain linear congruential generator, written out so
 * its numbers never change with the JDK; it is for drawing, never for security.
 */
final class Jitter {

    private static final long MULTIPLIER = 6_364_136_223_846_793_005L;
    private static final long INCREMENT = 1_442_695_040_888_963_407L;

    private long state;

    private Jitter(final long seed) {
        this.state = seed;
    }

    /* The wobble for one element, seeded by its map's title and its own name. */
    static Jitter of(final String map, final String element) {
        final String key = map + "\u0000" + element;
        long seed = 1_125_899_906_842_597L;
        for (int i = 0; i < key.length(); i++) {
            seed = 31 * seed + key.charAt(i);
        }
        return new Jitter(seed);
    }

    /* The next number from 0 up to 1. */
    double next() {
        state = state * MULTIPLIER + INCREMENT;
        return (state >>> 11) / (double) (1L << 53);
    }

    /* A number from minus the given amount to plus it. */
    double within(final double amount) {
        return (next() * 2 - 1) * amount;
    }

    /* A number between the two. */
    double between(final double low, final double high) {
        return low + next() * (high - low);
    }

    /* The point moved by up to the given amount each way. */
    Point shake(final Point point, final double amount) {
        return point.plus(within(amount), within(amount));
    }
}
