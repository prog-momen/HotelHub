package com.hotelhub.command;

import com.hotelhub.model.booking.Booking;
import com.hotelhub.service.BookingService;
import java.time.LocalDate;
import java.util.Objects;

public class CreateBookingCommand implements ReceptionistCommand {
    private final BookingService bookingService;
    private final int guestId;
    private final int roomNumber;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final boolean extraBedIncluded;
    private final boolean airportPickupIncluded;
    private final boolean lateCheckoutIncluded;
    private final String specialRequests;
    private Booking createdBooking;

    public CreateBookingCommand(
            BookingService bookingService,
            int guestId,
            int roomNumber,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            boolean extraBedIncluded,
            boolean airportPickupIncluded,
            boolean lateCheckoutIncluded,
            String specialRequests) {
        this.bookingService = Objects.requireNonNull(bookingService, "Booking service is required.");
        this.guestId = guestId;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.extraBedIncluded = extraBedIncluded;
        this.airportPickupIncluded = airportPickupIncluded;
        this.lateCheckoutIncluded = lateCheckoutIncluded;
        this.specialRequests = specialRequests;
    }

    @Override
    public void execute() {
        if (createdBooking == null) {
            createdBooking = bookingService.createBooking(
                    guestId,
                    roomNumber,
                    checkInDate,
                    checkOutDate,
                    extraBedIncluded,
                    airportPickupIncluded,
                    lateCheckoutIncluded,
                    specialRequests);
        } else {
            bookingService.restoreCreatedBooking(createdBooking);
        }
    }

    @Override
    public void undo() {
        if (createdBooking == null) {
            return;
        }
        bookingService.removePendingBooking(createdBooking.getBookingId());
    }

    public Booking getCreatedBooking() {
        return createdBooking;
    }

    @Override
    public String describeCommand() {
        String bookingReference = createdBooking != null ? "#" + createdBooking.getBookingId() : "(pending)";
        return "Create booking " + bookingReference + " for guest #" + guestId + " in room " + roomNumber;
    }
}
