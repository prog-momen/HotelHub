package com.hotelhub.model.room;

import java.math.BigDecimal;

public class DoubleRoom extends Room {
    private static final BigDecimal NIGHTLY_BASE_RATE = new BigDecimal("80");
    private static final BigDecimal NIGHTLY_BREAKFAST_FEE = new BigDecimal("10");

    public DoubleRoom(int roomNumber, RoomStatus initialStatus) {
        super(roomNumber, initialStatus);
    }

    @Override
    public String getRoomType() {
        return "DOUBLE";
    }

    @Override
    public BigDecimal calculateStayCharge(int numberOfNights) {
        BigDecimal combinedNightlyRate = NIGHTLY_BASE_RATE.add(NIGHTLY_BREAKFAST_FEE);
        return combinedNightlyRate.multiply(BigDecimal.valueOf(numberOfNights));
    }

    @Override
    public String getPricingSummary() {
        return "80.00/night + 10.00/night breakfast for two";
    }
}
