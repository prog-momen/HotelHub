package com.hotelhub.notification;

import com.hotelhub.model.booking.Booking;
import java.util.Objects;

public class EmailNotificationListener implements BookingLifecycleListener {
    private final EmailSender emailSender;

    public EmailNotificationListener(EmailSender emailSender) {
        this.emailSender = Objects.requireNonNull(emailSender, "Email sender is required.");
    }

    @Override
    public void onBookingStateChanged(BookingStateChangedEvent lifecycleEvent) {
        Booking affectedBooking = lifecycleEvent.getTargetBooking();
        String subject = "HotelHub Booking #" + affectedBooking.getBookingId()
                + " - " + lifecycleEvent.getCurrentStatus();
        String body = "Dear " + affectedBooking.getGuest().getFullName()
                + ", your booking for room " + affectedBooking.getRoom().getRoomNumber()
                + " is now " + lifecycleEvent.getCurrentStatus()
                + ". " + lifecycleEvent.getEventDetails();
        emailSender.sendEmail(affectedBooking.getGuest().getEmailAddress(), subject, body);
    }
}
