package com.hotelhub.model.booking;

import com.hotelhub.exception.InvalidBookingException;
import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.model.guest.Guest;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;
import com.hotelhub.pricing.PriceCalculator;
import com.hotelhub.pricing.PricingPolicy;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingBuilder {
    private int bookingId;
    private Guest guest;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private boolean extraBedIncluded;
    private boolean airportPickupIncluded;
    private boolean lateCheckoutIncluded;
    private String specialRequests;
    private PricingPolicy pricingPolicy;

    public BookingBuilder bookingId(int bookingId) {
        this.bookingId = bookingId;
        return this;
    }

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dates(LocalDate checkInDate, LocalDate checkOutDate) {
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        return this;
    }

    public BookingBuilder extraBed(boolean extraBedIncluded) {
        this.extraBedIncluded = extraBedIncluded;
        return this;
    }

    public BookingBuilder airportPickup(boolean airportPickupIncluded) {
        this.airportPickupIncluded = airportPickupIncluded;
        return this;
    }

    public BookingBuilder lateCheckout(boolean lateCheckoutIncluded) {
        this.lateCheckoutIncluded = lateCheckoutIncluded;
        return this;
    }

    public BookingBuilder specialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
        return this;
    }

    public BookingBuilder pricingPolicy(PricingPolicy pricingPolicy) {
        this.pricingPolicy = pricingPolicy;
        return this;
    }

    public Booking build() {
        if (bookingId <= 0) {
            throw new InvalidBookingException("Booking ID must be positive.");
        }
        if (guest == null) {
            throw new InvalidBookingException("Guest is required to create a booking.");
        }
        if (room == null) {
            throw new InvalidBookingException("Room is required to create a booking.");
        }
        if (pricingPolicy == null) {
            throw new InvalidBookingException("Pricing policy is required to create a booking.");
        }

        DateRange stayPeriod = DateRange.of(checkInDate, checkOutDate);
        if (!room.canAcceptFutureBooking()) {
            throw new RoomNotAvailableException(
                    "Room " + room.getRoomNumber() + " is under " + room.getCurrentStatus()
                            + " and cannot be booked.");
        }

        BookingExtras extras = new BookingExtras(
                extraBedIncluded,
                airportPickupIncluded,
                lateCheckoutIncluded,
                specialRequests);

        PriceCalculator decoratedCalculator = extras.buildDecoratedPriceCalculator();
        BigDecimal subtotalAmount = decoratedCalculator.calculateSubtotal(room, stayPeriod.numberOfNights());
        Money calculatedTotal = pricingPolicy.calculateFinalTotal(
                subtotalAmount,
                stayPeriod.getCheckInDate(),
                stayPeriod.numberOfNights(),
                guest.getMembershipLevel());

        return new Booking(
                bookingId,
                guest,
                room,
                stayPeriod,
                extras,
                calculatedTotal,
                pricingPolicy.getPolicyName());
    }
}
