package com.hotelhub.service;

import com.hotelhub.exception.ResourceNotFoundException;
import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.booking.BookingState;
import com.hotelhub.model.booking.BookingStatus;
import com.hotelhub.model.guest.Guest;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.BookingStateChangedEvent;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.pricing.PricingPolicy;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.GuestRepository;
import com.hotelhub.repository.RoomRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final PaymentGateway paymentGateway;
    private final BookingEventPublisher eventPublisher;
    private final Clock clock;
    private PricingPolicy activePricingPolicy;
    private RefundPolicy activeRefundPolicy;

    public BookingService(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            GuestRepository guestRepository,
            PaymentGateway paymentGateway,
            BookingEventPublisher eventPublisher,
            PricingPolicy initialPricingPolicy,
            RefundPolicy initialRefundPolicy,
            Clock clock) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "Booking repository is required.");
        this.roomRepository = Objects.requireNonNull(roomRepository, "Room repository is required.");
        this.guestRepository = Objects.requireNonNull(guestRepository, "Guest repository is required.");
        this.paymentGateway = Objects.requireNonNull(paymentGateway, "Payment gateway is required.");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Event publisher is required.");
        this.activePricingPolicy = Objects.requireNonNull(initialPricingPolicy, "Pricing policy is required.");
        this.activeRefundPolicy = Objects.requireNonNull(initialRefundPolicy, "Refund policy is required.");
        this.clock = Objects.requireNonNull(clock, "Clock is required.");
    }

    public Booking createBooking(
            int guestId,
            int roomNumber,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            boolean extraBed,
            boolean airportPickup,
            boolean lateCheckout,
            String specialRequests) {
        Guest targetGuest = guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException("Guest #" + guestId + " was not found."));
        Room targetRoom = roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Room " + roomNumber + " was not found."));

        int generatedBookingId = bookingRepository.nextId();
        Booking createdBooking = Booking.builder()
                .bookingId(generatedBookingId)
                .guest(targetGuest)
                .room(targetRoom)
                .dates(checkInDate, checkOutDate)
                .extraBed(extraBed)
                .airportPickup(airportPickup)
                .lateCheckout(lateCheckout)
                .specialRequests(specialRequests)
                .pricingPolicy(activePricingPolicy)
                .build();

        ensureRoomScheduleIsFree(targetRoom, createdBooking.getStayPeriod(), generatedBookingId);
        bookingRepository.save(createdBooking);
        eventPublisher.publishStateChanged(new BookingStateChangedEvent(
                createdBooking,
                null,
                BookingStatus.PENDING,
                LocalDateTime.now(clock),
                "Booking created; total price " + createdBooking.getTotalPrice()
                        + " (" + activePricingPolicy.getPolicyName() + ")"));
        return createdBooking;
    }

    public void restoreCreatedBooking(Booking bookingToRestore) {
        Objects.requireNonNull(bookingToRestore, "Booking to restore is required.");
        Room targetRoom = bookingToRestore.getRoom();
        if (!targetRoom.canAcceptFutureBooking()) {
            throw new RoomNotAvailableException(
                    "Room " + targetRoom.getRoomNumber() + " is currently " + targetRoom.getCurrentStatus() + ".");
        }
        ensureRoomScheduleIsFree(targetRoom, bookingToRestore.getStayPeriod(), bookingToRestore.getBookingId());
        bookingRepository.save(bookingToRestore);
    }

    public void removePendingBooking(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.ensurePendingForCreationUndo();
        bookingRepository.remove(bookingId);
    }

    public Booking payBooking(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.pay(paymentGateway, eventPublisher, LocalDateTime.now(clock));
        return targetBooking;
    }

    public Booking checkIn(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.checkIn(LocalDate.now(clock), eventPublisher, LocalDateTime.now(clock));
        return targetBooking;
    }

    public Booking checkOut(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.checkOut(eventPublisher, LocalDateTime.now(clock));
        return targetBooking;
    }

    public Money cancelBooking(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        return targetBooking.cancel(
                activeRefundPolicy,
                LocalDate.now(clock),
                eventPublisher,
                LocalDateTime.now(clock));
    }

    public Booking markNoShow(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.markNoShow(LocalDate.now(clock), eventPublisher, LocalDateTime.now(clock));
        return targetBooking;
    }

    public void undoCheckIn(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.revertCheckInToConfirmed();
    }

    public void undoCheckOut(int bookingId) {
        Booking targetBooking = getBookingById(bookingId);
        targetBooking.revertCheckOutToCheckedIn();
    }

    public void undoCancellation(int bookingId, BookingState previousState) {
        Booking targetBooking = getBookingById(bookingId);
        ensureRoomScheduleIsFree(
                targetBooking.getRoom(),
                targetBooking.getStayPeriod(),
                targetBooking.getBookingId());
        targetBooking.revertCancellation(previousState);
    }

    public void setActivePricingPolicy(PricingPolicy replacementPolicy) {
        this.activePricingPolicy = Objects.requireNonNull(replacementPolicy, "Pricing policy is required.");
    }

    public PricingPolicy getActivePricingPolicy() {
        return activePricingPolicy;
    }

    public void setActiveRefundPolicy(RefundPolicy replacementPolicy) {
        this.activeRefundPolicy = Objects.requireNonNull(replacementPolicy, "Refund policy is required.");
    }

    public RefundPolicy getActiveRefundPolicy() {
        return activeRefundPolicy;
    }

    public Booking getBookingById(int bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking #" + bookingId + " was not found."));
    }

    public List<Booking> listAllBookings() {
        return bookingRepository.findAll();
    }

    private void ensureRoomScheduleIsFree(Room targetRoom, DateRange requestedPeriod, int ignoredBookingId) {
        List<Booking> existingBookings = bookingRepository.findByRoomNumber(targetRoom.getRoomNumber());
        for (Booking existingBooking : existingBookings) {
            if (existingBooking.getBookingId() == ignoredBookingId) {
                continue;
            }
            if (existingBooking.occupiesSchedule()
                    && existingBooking.getStayPeriod().overlaps(requestedPeriod)) {
                throw new RoomNotAvailableException(
                        "Room " + targetRoom.getRoomNumber()
                                + " is already booked for overlapping dates ("
                                + existingBooking.getStayPeriod() + ").");
            }
        }
    }
}
