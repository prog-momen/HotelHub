package com.hotelhub.command;

import com.hotelhub.service.BookingService;
import java.util.Objects;

public class CheckInCommand implements ReceptionistCommand {
    private final BookingService bookingService;
    private final int bookingId;

    public CheckInCommand(BookingService bookingService, int bookingId) {
        this.bookingService = Objects.requireNonNull(bookingService, "Booking service is required.");
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkIn(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCheckIn(bookingId);
    }

    @Override
    public String describeCommand() {
        return "Check in booking #" + bookingId;
    }
}
