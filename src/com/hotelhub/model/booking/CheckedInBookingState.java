package com.hotelhub.model.booking;

import com.hotelhub.notification.BookingEventPublisher;
import java.time.LocalDateTime;

public class CheckedInBookingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public boolean occupiesSchedule() {
        return true;
    }

    @Override
    public boolean countsTowardMonthlyOccupancy() {
        return true;
    }

    @Override
    public void checkOut(
            Booking targetBooking,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        targetBooking.getRoom().markDirty();
        targetBooking.transitionTo(
                new CheckedOutBookingState(),
                eventPublisher,
                actionTimestamp,
                "Guest checked out of room " + targetBooking.getRoom().getRoomNumber());
        targetBooking.notifyRoomCheckedOut(eventPublisher, actionTimestamp);
    }
}
