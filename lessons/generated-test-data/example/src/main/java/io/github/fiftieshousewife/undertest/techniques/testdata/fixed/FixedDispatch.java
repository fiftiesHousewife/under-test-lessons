package io.github.fiftieshousewife.undertest.techniques.testdata.fixed;

import io.github.fiftieshousewife.undertest.techniques.testdata.Address;
import io.github.fiftieshousewife.undertest.techniques.testdata.DeliveryRates;
import io.github.fiftieshousewife.undertest.techniques.testdata.Dispatch;
import io.github.fiftieshousewife.undertest.techniques.testdata.Order;
import java.util.ArrayList;
import java.util.List;

/** FIXED: charges by the country the order is delivered to, and labels every line of the delivery address. */
public final class FixedDispatch implements Dispatch {

    @Override
    public long chargeFor(final Order order) {
        final Address deliveredTo = order.getDeliveryAddress();
        return DeliveryRates.charge(deliveredTo.getCountry(), order.getSubtotal());
    }

    @Override
    public List<String> labelFor(final Order order) {
        final Address to = order.getDeliveryAddress();
        final List<String> label = new ArrayList<>(List.of(order.getCustomer().getName(), to.getLine1()));
        if (to.getLine2() != null && !to.getLine2().isBlank()) {
            label.add(to.getLine2());
        }
        label.add(to.townLine());
        label.add(to.getCountry());
        return List.copyOf(label);
    }
}
