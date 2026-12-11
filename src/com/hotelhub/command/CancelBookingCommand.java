package com.hotelhub.command;

import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.booking.BookingState;
import com.hotelhub.model.value.Money;
import com.hotelhub.service.BookingService;
import java.util.Objects;

public class CancelBookingCommand implements ReceptionistCommand {
    private final BookingService bookingService;
    private final int bookingId;
    private BookingState stateBeforeCancellation;
    private Money issuedRefund = Money.ZERO;

    public CancelBookingCommand(BookingService bookingService, int bookingId) {
        this.bookingService = Objects.requireNonNull(bookingService, "Booking service is required.");
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        Booking targetBooking = bookingService.getBookingById(bookingId);
        stateBeforeCancellation = targetBooking.getCurrentState();
        issuedRefund = bookingService.cancelBooking(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCancellation(bookingId, stateBeforeCancellation);
    }

    public Money getIssuedRefund() {
        return issuedRefund;
    }

    @Override
    public String describeCommand() {
        return "Cancel booking #" + bookingId + " (refund: " + issuedRefund + ")";
    }
}
