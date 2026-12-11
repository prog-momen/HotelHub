package com.hotelhub.pricing;

import com.hotelhub.model.room.Room;
import java.math.BigDecimal;

public class ExtraBedDecorator extends PriceCalculatorDecorator {
    private static final BigDecimal NIGHTLY_EXTRA_BED_FEE = new BigDecimal("15");

    public ExtraBedDecorator(PriceCalculator wrappedCalculator) {
        super(wrappedCalculator);
    }

    @Override
    public BigDecimal calculateSubtotal(Room targetRoom, int numberOfNights) {
        BigDecimal extraBedCharge = NIGHTLY_EXTRA_BED_FEE.multiply(BigDecimal.valueOf(numberOfNights));
        return super.calculateSubtotal(targetRoom, numberOfNights).add(extraBedCharge);
    }

    @Override
    public String describeCharges() {
        return super.describeCharges() + " + Extra bed (15/night)";
    }
}
