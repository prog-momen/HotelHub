package com.hotelhub.model.room;

import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.exception.UndoNotAllowedException;
import java.math.BigDecimal;
import java.util.Objects;

public abstract class Room {
    private final int roomNumber;
    private RoomStatus currentStatus;

    protected Room(int roomNumber, RoomStatus initialStatus) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        this.roomNumber = roomNumber;
        this.currentStatus = Objects.requireNonNull(initialStatus, "Initial room status is required.");
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomStatus getCurrentStatus() {
        return currentStatus;
    }

    public boolean canAcceptFutureBooking() {
        return currentStatus.isBookableForFutureDates();
    }

    public boolean canCheckIn() {
        return currentStatus.isReadyForCheckIn();
    }

    public void markOccupied() {
        if (!currentStatus.isReadyForCheckIn()) {
            throw new RoomNotAvailableException(
                    "Room " + roomNumber + " cannot be checked into while status is " + currentStatus + ".");
        }
        this.currentStatus = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        this.currentStatus = RoomStatus.DIRTY;
    }

    public void markCleaned() {
        if (currentStatus == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException(
                    "Room " + roomNumber + " is under maintenance and cannot be marked available by cleaning.");
        }
        if (currentStatus == RoomStatus.OCCUPIED) {
            throw new RoomNotAvailableException(
                    "Room " + roomNumber + " is currently occupied.");
        }
        this.currentStatus = RoomStatus.AVAILABLE;
    }

    public void restoreOccupiedAfterUndoCheckOut() {
        if (currentStatus != RoomStatus.DIRTY) {
            throw new UndoNotAllowedException(
                    "Cannot undo check-out: room " + roomNumber + " is already " + currentStatus + ".");
        }
        this.currentStatus = RoomStatus.OCCUPIED;
    }

    public void restoreAvailableAfterUndoCheckIn() {
        if (currentStatus != RoomStatus.OCCUPIED) {
            throw new UndoNotAllowedException(
                    "Cannot undo check-in: room " + roomNumber + " is currently " + currentStatus + ".");
        }
        this.currentStatus = RoomStatus.AVAILABLE;
    }

    public abstract String getRoomType();

    public abstract BigDecimal calculateStayCharge(int numberOfNights);

    public abstract String getPricingSummary();

    @Override
    public String toString() {
        return "Room " + roomNumber + " [" + getRoomType() + ", " + currentStatus + "]";
    }
}
