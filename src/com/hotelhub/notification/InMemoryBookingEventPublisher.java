package com.hotelhub.notification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InMemoryBookingEventPublisher implements BookingEventPublisher {
    private final List<BookingLifecycleListener> lifecycleListeners;
    private final List<RoomCheckOutListener> checkOutListeners;

    public InMemoryBookingEventPublisher(
            List<BookingLifecycleListener> lifecycleListeners,
            List<RoomCheckOutListener> checkOutListeners) {
        this.lifecycleListeners = new ArrayList<>(
                Objects.requireNonNull(lifecycleListeners, "Lifecycle listeners are required."));
        this.checkOutListeners = new ArrayList<>(
                Objects.requireNonNull(checkOutListeners, "Check-out listeners are required."));
    }

    @Override
    public void publishStateChanged(BookingStateChangedEvent lifecycleEvent) {
        for (BookingLifecycleListener listener : lifecycleListeners) {
            listener.onBookingStateChanged(lifecycleEvent);
        }
    }

    @Override
    public void publishRoomCheckedOut(RoomCheckOutEvent checkOutEvent) {
        for (RoomCheckOutListener listener : checkOutListeners) {
            listener.onRoomCheckedOut(checkOutEvent);
        }
    }
}
