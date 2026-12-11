package com.hotelhub.notification;

public interface BookingLifecycleListener {
    void onBookingStateChanged(BookingStateChangedEvent lifecycleEvent);
}
