package com.hotelhub.command;

import com.hotelhub.service.BookingService;
import com.hotelhub.service.HousekeepingService;
import java.util.Objects;

public class CheckOutCommand implements ReceptionistCommand {
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final int bookingId;

    public CheckOutCommand(
            BookingService bookingService,
            HousekeepingService housekeepingService,
            int bookingId) {
        this.bookingService = Objects.requireNonNull(bookingService, "Booking service is required.");
        this.housekeepingService = Objects.requireNonNull(housekeepingService, "Housekeeping service is required.");
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkOut(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCheckOut(bookingId);
        housekeepingService.removePendingTasksForBooking(bookingId);
    }

    @Override
    public String describeCommand() {
        return "Check out booking #" + bookingId;
    }
}
