package com.hotelhub.model.room;

import java.math.BigDecimal;

public class SuiteRoom extends Room {
    private static final BigDecimal NIGHTLY_BASE_RATE = new BigDecimal("150");
    private static final BigDecimal NIGHTLY_BUTLER_FEE = new BigDecimal("30");
    private static final BigDecimal ONE_TIME_WELCOME_BASKET_FEE = new BigDecimal("25");

    public SuiteRoom(int roomNumber, RoomStatus initialStatus) {
        super(roomNumber, initialStatus);
    }

    @Override
    public String getRoomType() {
        return "SUITE";
    }

    @Override
    public BigDecimal calculateStayCharge(int numberOfNights) {
        BigDecimal combinedNightlyRate = NIGHTLY_BASE_RATE.add(NIGHTLY_BUTLER_FEE);
        return combinedNightlyRate
                .multiply(BigDecimal.valueOf(numberOfNights))
                .add(ONE_TIME_WELCOME_BASKET_FEE);
    }

    @Override
    public String getPricingSummary() {
        return "150.00/night + 30.00/night butler + 25.00 welcome basket";
    }
}
