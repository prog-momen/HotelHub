package com.hotelhub.pricing;

import com.hotelhub.model.room.Room;
import java.math.BigDecimal;
import java.util.Objects;

public abstract class PriceCalculatorDecorator implements PriceCalculator {
    protected final PriceCalculator wrappedCalculator;

    protected PriceCalculatorDecorator(PriceCalculator wrappedCalculator) {
        this.wrappedCalculator = Objects.requireNonNull(wrappedCalculator, "Wrapped price calculator is required.");
    }

    @Override
    public BigDecimal calculateSubtotal(Room targetRoom, int numberOfNights) {
        return wrappedCalculator.calculateSubtotal(targetRoom, numberOfNights);
    }

    @Override
    public String describeCharges() {
        return wrappedCalculator.describeCharges();
    }
}
