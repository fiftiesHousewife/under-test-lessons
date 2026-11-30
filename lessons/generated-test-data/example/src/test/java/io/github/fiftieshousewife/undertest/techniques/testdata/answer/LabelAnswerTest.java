package io.github.fiftieshousewife.undertest.techniques.testdata.answer;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiftieshousewife.undertest.techniques.testdata.Address;
import io.github.fiftieshousewife.undertest.techniques.testdata.Dispatches;
import io.github.fiftieshousewife.undertest.techniques.testdata.Order;
import org.instancio.Instancio;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/* The exercise's answer: any order at all, and its label must show every line of the delivery address. */
@ExtendWith(InstancioExtension.class)
class LabelAnswerTest {

    @Test
    void theLabelShowsEveryLineOfTheDeliveryAddress() {
        final Order order = Instancio.create(Order.class);
        final Address to = order.getDeliveryAddress();
        assertThat(Dispatches.chosen().labelFor(order)).as("label")
                .contains(to.getLine1(), to.getLine2(), to.townLine(), to.getCountry());
    }
}
