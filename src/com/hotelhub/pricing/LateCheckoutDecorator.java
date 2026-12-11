package com.hotelhub.pricing;

import com.hotelhub.model.room.Room;
import java.math.BigDecimal;

public class LateCheckoutDecorator extends PriceCalculatorDecorator {
    private static final BigDecimal ONE_TIME_LATE_CHECKOUT_FEE = new BigDecimal("25");

    public LateCheckoutDecorator(PriceCalculator wrappedCalculator) {
        super(wrappedCalculator);
    }

    @Override
    public BigDecimal calculateSubtotal(Room targetRoom, int numberOfNights) {
        return super.calculateSubtotal(targetRoom, numberOfNights).add(ONE_TIME_LATE_CHECKOUT_FEE);
    }

    @Override
    public String describeCharges() {
        return super.describeCharges() + " + Late checkout (25 once)";
    }
}
