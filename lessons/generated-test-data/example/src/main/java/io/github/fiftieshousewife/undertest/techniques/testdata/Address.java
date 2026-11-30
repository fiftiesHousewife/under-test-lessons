package io.github.fiftieshousewife.undertest.techniques.testdata;

import lombok.Builder;
import lombok.Value;

/** A postal address: two street lines, the suburb, state and postcode, and the country. */
@Value
@Builder
public class Address {

    String line1;
    String line2;
    String suburb;
    String state;
    String postcode;
    String country;

    /** The line a label prints for the suburb, state and postcode, such as "Sydney NSW 2000". */
    public String townLine() {
        return suburb + " " + state + " " + postcode;
    }
}
