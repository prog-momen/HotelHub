package com.hotelhub.notification;

public interface BookingEventPublisher {
    void publishStateChanged(BookingStateChangedEvent lifecycleEvent);

    void publishRoomCheckedOut(RoomCheckOutEvent checkOutEvent);
}
