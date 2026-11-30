package io.github.fiftieshousewife.undertest.techniques.testdata;

import java.util.List;

/** Sends an order out: what delivery costs, and the lines printed on the parcel's label. */
public interface Dispatch {

    /** What delivering the order costs, in Australian cents. */
    long chargeFor(Order order);

    /** The lines of the parcel's label: the customer's name, then the delivery address. */
    List<String> labelFor(Order order);
}
