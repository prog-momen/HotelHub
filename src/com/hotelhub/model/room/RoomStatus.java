package com.hotelhub.model.room;

public enum RoomStatus {
    AVAILABLE(true, true),
    OCCUPIED(true, false),
    DIRTY(true, false),
    MAINTENANCE(false, false);

    private final boolean bookableForFutureDates;
    private final boolean readyForCheckIn;

    RoomStatus(boolean bookableForFutureDates, boolean readyForCheckIn) {
        this.bookableForFutureDates = bookableForFutureDates;
        this.readyForCheckIn = readyForCheckIn;
    }

    public boolean isBookableForFutureDates() {
        return bookableForFutureDates;
    }

    public boolean isReadyForCheckIn() {
        return readyForCheckIn;
    }
}
