package com.hotelhub.model.booking;

public class CancelledBookingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CANCELLED;
    }
}
