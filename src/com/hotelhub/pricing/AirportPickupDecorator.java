package com.hotelhub.pricing;

import com.hotelhub.model.room.Room;
import java.math.BigDecimal;

public class AirportPickupDecorator extends PriceCalculatorDecorator {
    private static final BigDecimal ONE_TIME_PICKUP_FEE = new BigDecimal("20");

    public AirportPickupDecorator(PriceCalculator wrappedCalculator) {
        super(wrappedCalculator);
    }

    @Override
    public BigDecimal calculateSubtotal(Room targetRoom, int numberOfNights) {
        return super.calculateSubtotal(targetRoom, numberOfNights).add(ONE_TIME_PICKUP_FEE);
    }

    @Override
    public String describeCharges() {
        return super.describeCharges() + " + Airport pickup (20 once)";
    }
}
