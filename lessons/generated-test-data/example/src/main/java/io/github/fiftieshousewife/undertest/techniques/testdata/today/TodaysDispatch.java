package io.github.fiftieshousewife.undertest.techniques.testdata.today;

import io.github.fiftieshousewife.undertest.techniques.testdata.Address;
import io.github.fiftieshousewife.undertest.techniques.testdata.DeliveryRates;
import io.github.fiftieshousewife.undertest.techniques.testdata.Dispatch;
import io.github.fiftieshousewife.undertest.techniques.testdata.Order;
import java.util.List;

/** TODAY: charges by the country of the customer's billing address, and labels the parcel without the second line. */
public final class TodaysDispatch implements Dispatch {

    @Override
    public long chargeFor(final Order order) {
        final Address billedTo = order.getCustomer().getBillingAddress();
        return DeliveryRates.charge(billedTo.getCountry(), order.getSubtotal());
    }

    @Override
    public List<String> labelFor(final Order order) {
        final Address to = order.getDeliveryAddress();
        return List.of(order.getCustomer().getName(), to.getLine1(), to.townLine(), to.getCountry());
    }
}
