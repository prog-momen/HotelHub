package com.hotelhub.notification;

import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.booking.BookingStatus;
import java.time.LocalDateTime;
import java.util.Objects;

public final class BookingStateChangedEvent {
    private final Booking targetBooking;
    private final BookingStatus previousStatus;
    private final BookingStatus currentStatus;
    private final LocalDateTime occurredAt;
    private final String eventDetails;

    public BookingStateChangedEvent(
            Booking targetBooking,
            BookingStatus previousStatus,
            BookingStatus currentStatus,
            LocalDateTime occurredAt,
            String eventDetails) {
        this.targetBooking = Objects.requireNonNull(targetBooking, "Target booking is required.");
        this.previousStatus = previousStatus;
        this.currentStatus = Objects.requireNonNull(currentStatus, "Current status is required.");
        this.occurredAt = Objects.requireNonNull(occurredAt, "Event timestamp is required.");
        this.eventDetails = eventDetails == null ? "" : eventDetails;
    }

    public Booking getTargetBooking() {
        return targetBooking;
    }

    public BookingStatus getPreviousStatus() {
        return previousStatus;
    }

    public BookingStatus getCurrentStatus() {
        return currentStatus;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public String getEventDetails() {
        return eventDetails;
    }
}
