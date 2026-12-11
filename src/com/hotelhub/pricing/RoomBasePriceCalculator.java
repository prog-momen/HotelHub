package com.hotelhub.pricing;

import com.hotelhub.model.room.Room;
import java.math.BigDecimal;
import java.util.Objects;

public class RoomBasePriceCalculator implements PriceCalculator {
    @Override
    public BigDecimal calculateSubtotal(Room targetRoom, int numberOfNights) {
        Objects.requireNonNull(targetRoom, "Target room is required.");
        if (numberOfNights <= 0) {
            throw new IllegalArgumentException("Number of nights must be positive.");
        }
        return targetRoom.calculateStayCharge(numberOfNights);
    }

    @Override
    public String describeCharges() {
        return "Base room charges";
    }
}
