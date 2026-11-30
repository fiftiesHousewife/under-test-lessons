package io.github.fiftieshousewife.undertest.techniques.testdata;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

/** An order: who placed it, where it goes, what the goods cost in Australian cents, and a note for the courier. */
@Value
@Builder
public class Order {

    String orderNumber;
    Customer customer;
    Address deliveryAddress;
    long subtotal;
    LocalDate placedOn;
    String deliveryNote;
}
