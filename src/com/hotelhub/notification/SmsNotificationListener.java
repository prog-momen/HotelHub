package com.hotelhub.notification;

import com.hotelhub.model.booking.Booking;
import java.util.Objects;

public class SmsNotificationListener implements BookingLifecycleListener {
    private final SmsSender smsSender;

    public SmsNotificationListener(SmsSender smsSender) {
        this.smsSender = Objects.requireNonNull(smsSender, "SMS sender is required.");
    }

    @Override
    public void onBookingStateChanged(BookingStateChangedEvent lifecycleEvent) {
        Booking affectedBooking = lifecycleEvent.getTargetBooking();
        affectedBooking.getGuest().getPhoneNumber().ifPresent(phoneNumber -> {
            String smsMessage = "HotelHub: Booking #" + affectedBooking.getBookingId()
                    + " status is " + lifecycleEvent.getCurrentStatus()
                    + " (Room " + affectedBooking.getRoom().getRoomNumber() + ").";
            smsSender.sendSms(phoneNumber, smsMessage);
        });
    }
}
