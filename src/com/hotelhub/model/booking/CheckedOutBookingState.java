package com.hotelhub.model.booking;

public class CheckedOutBookingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public boolean countsTowardMonthlyOccupancy() {
        return true;
    }
}
