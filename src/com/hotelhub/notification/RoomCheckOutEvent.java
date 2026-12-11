package com.hotelhub.notification;

import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.room.Room;
import java.time.LocalDateTime;
import java.util.Objects;

public final class RoomCheckOutEvent {
    private final Booking completedBooking;
    private final Room checkedOutRoom;
    private final LocalDateTime occurredAt;

    public RoomCheckOutEvent(Booking completedBooking, Room checkedOutRoom, LocalDateTime occurredAt) {
        this.completedBooking = Objects.requireNonNull(completedBooking, "Completed booking is required.");
        this.checkedOutRoom = Objects.requireNonNull(checkedOutRoom, "Checked-out room is required.");
        this.occurredAt = Objects.requireNonNull(occurredAt, "Event timestamp is required.");
    }

    public Booking getCompletedBooking() {
        return completedBooking;
    }

    public Room getCheckedOutRoom() {
        return checkedOutRoom;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
