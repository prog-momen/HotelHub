package com.hotelhub.notification;

import com.hotelhub.service.HousekeepingService;
import java.util.Objects;

public class HousekeepingCheckOutListener implements RoomCheckOutListener {
    private final HousekeepingService housekeepingService;

    public HousekeepingCheckOutListener(HousekeepingService housekeepingService) {
        this.housekeepingService = Objects.requireNonNull(housekeepingService, "Housekeeping service is required.");
    }

    @Override
    public void onRoomCheckedOut(RoomCheckOutEvent checkOutEvent) {
        housekeepingService.createCleaningTask(
                checkOutEvent.getCheckedOutRoom().getRoomNumber(),
                checkOutEvent.getCompletedBooking().getBookingId(),
                checkOutEvent.getOccurredAt());
    }
}
