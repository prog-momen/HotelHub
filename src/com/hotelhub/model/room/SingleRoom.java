package com.hotelhub.model.room;

import java.math.BigDecimal;

public class SingleRoom extends Room {
    private static final BigDecimal NIGHTLY_RATE = new BigDecimal("50");

    public SingleRoom(int roomNumber, RoomStatus initialStatus) {
        super(roomNumber, initialStatus);
    }

    @Override
    public String getRoomType() {
        return "SINGLE";
    }

    @Override
    public BigDecimal calculateStayCharge(int numberOfNights) {
        return NIGHTLY_RATE.multiply(BigDecimal.valueOf(numberOfNights));
    }

    @Override
    public String getPricingSummary() {
        return "50.00/night";
    }
}
