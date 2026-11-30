package io.github.fiftieshousewife.undertest.techniques.concurrency;

/**
 * A theatre's box office, selling the last seats of a show. Customers book from many web servers' threads at once, so
 * every method may be called by several threads together, and each must behave as if the calls came one at a time.
 */
public interface BoxOffice {

    /** Takes one seat, if any is left: true if the customer got one, false if the show is sold out. */
    boolean reserve();

    /** Hands one seat back, from a customer who cancelled. */
    void cancel();

    /** How many seats are still for sale. */
    int seatsLeft();
}
