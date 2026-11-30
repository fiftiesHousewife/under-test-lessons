package io.github.fiftieshousewife.undertest.techniques.testdata;

import lombok.Builder;
import lombok.Value;

/** A customer of the shop: their name, how to reach them, and the address their bills go to. */
@Value
@Builder
public class Customer {

    String name;
    String email;
    String phone;
    Address billingAddress;
}
