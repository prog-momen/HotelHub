package com.hotelhub.model.booking;

public class NoShowBookingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.NO_SHOW;
    }
}
