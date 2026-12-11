package com.hotelhub.model.booking;

import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.model.guest.Guest;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.BookingStateChangedEvent;
import com.hotelhub.notification.RoomCheckOutEvent;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.payment.PaymentReceipt;
import com.hotelhub.pricing.RefundPolicy;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public class Booking {
    private final int bookingId;
    private final Guest guest;
    private final Room room;
    private final DateRange stayPeriod;
    private final BookingExtras bookingExtras;
    private final Money totalPrice;
    private final String appliedPricingPolicyName;
    private BookingState currentState;
    private PaymentReceipt paymentReceipt;
    private Money refundedAmount;

    Booking(
            int bookingId,
            Guest guest,
            Room room,
            DateRange stayPeriod,
            BookingExtras bookingExtras,
            Money totalPrice,
            String appliedPricingPolicyName) {
        this.bookingId = bookingId;
        this.guest = Objects.requireNonNull(guest, "Guest is required.");
        this.room = Objects.requireNonNull(room, "Room is required.");
        this.stayPeriod = Objects.requireNonNull(stayPeriod, "Stay period is required.");
        this.bookingExtras = Objects.requireNonNull(bookingExtras, "Booking extras are required.");
        this.totalPrice = Objects.requireNonNull(totalPrice, "Total price is required.");
        this.appliedPricingPolicyName = Objects.requireNonNull(
                appliedPricingPolicyName, "Applied pricing policy name is required.");
        this.currentState = new PendingBookingState();
        this.refundedAmount = Money.ZERO;
    }

    public static BookingBuilder builder() {
        return new BookingBuilder();
    }

    public int getBookingId() {
        return bookingId;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getStayPeriod() {
        return stayPeriod;
    }

    public BookingExtras getBookingExtras() {
        return bookingExtras;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public String getAppliedPricingPolicyName() {
        return appliedPricingPolicyName;
    }

    public BookingStatus getStatus() {
        return currentState.getStatus();
    }

    public BookingState getCurrentState() {
        return currentState;
    }

    public boolean occupiesSchedule() {
        return currentState.occupiesSchedule();
    }

    public boolean countsTowardMonthlyOccupancy() {
        return currentState.countsTowardMonthlyOccupancy();
    }

    public Optional<PaymentReceipt> getPaymentReceipt() {
        return Optional.ofNullable(paymentReceipt);
    }

    public Money getPaidAmount() {
        return paymentReceipt != null ? paymentReceipt.getChargedAmount() : Money.ZERO;
    }

    public Money getRefundedAmount() {
        return refundedAmount;
    }

    public void pay(
            PaymentGateway paymentGateway,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        currentState.pay(this, paymentGateway, eventPublisher, actionTimestamp);
    }

    public void checkIn(
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        currentState.checkIn(this, currentDate, eventPublisher, actionTimestamp);
    }

    public void checkOut(
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        currentState.checkOut(this, eventPublisher, actionTimestamp);
    }

    public Money cancel(
            RefundPolicy refundPolicy,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        return currentState.cancel(this, refundPolicy, currentDate, eventPublisher, actionTimestamp);
    }

    public void markNoShow(
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        currentState.markNoShow(this, currentDate, eventPublisher, actionTimestamp);
    }

    public void revertCheckInToConfirmed() {
        if (currentState.getStatus() != BookingStatus.CHECKED_IN) {
            throw new UndoNotAllowedException(
                    "Cannot undo check-in: booking #" + bookingId + " is currently " + getStatus() + ".");
        }
        room.restoreAvailableAfterUndoCheckIn();
        this.currentState = new ConfirmedBookingState();
    }

    public void revertCheckOutToCheckedIn() {
        if (currentState.getStatus() != BookingStatus.CHECKED_OUT) {
            throw new UndoNotAllowedException(
                    "Cannot undo check-out: booking #" + bookingId + " is currently " + getStatus() + ".");
        }
        room.restoreOccupiedAfterUndoCheckOut();
        this.currentState = new CheckedInBookingState();
    }

    public void revertCancellation(BookingState previousState) {
        if (currentState.getStatus() != BookingStatus.CANCELLED) {
            throw new UndoNotAllowedException(
                    "Cannot undo cancellation: booking #" + bookingId + " is currently " + getStatus() + ".");
        }
        if (refundedAmount.isPositive()) {
            throw new UndoNotAllowedException(
                    "Cannot undo cancellation for booking #" + bookingId
                            + ": a refund of " + refundedAmount + " has already been paid.");
        }
        this.currentState = Objects.requireNonNull(previousState, "Previous state is required.");
    }

    public void ensurePendingForCreationUndo() {
        if (!currentState.isPendingForCreationUndo()) {
            throw new UndoNotAllowedException(
                    "Cannot undo creation of booking #" + bookingId
                            + " because its state is now " + getStatus() + ".");
        }
    }

    void recordPaymentReceipt(PaymentReceipt receipt) {
        this.paymentReceipt = Objects.requireNonNull(receipt, "Payment receipt is required.");
    }

    void recordRefund(Money issuedRefund) {
        this.refundedAmount = Objects.requireNonNull(issuedRefund, "Refund amount is required.");
    }

    void transitionTo(
            BookingState nextState,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp,
            String eventDetails) {
        BookingStatus previousStatus = this.currentState.getStatus();
        this.currentState = Objects.requireNonNull(nextState, "Next state is required.");
        eventPublisher.publishStateChanged(new BookingStateChangedEvent(
                this, previousStatus, nextState.getStatus(), actionTimestamp, eventDetails));
    }

    void notifyRoomCheckedOut(BookingEventPublisher eventPublisher, LocalDateTime actionTimestamp) {
        eventPublisher.publishRoomCheckedOut(new RoomCheckOutEvent(this, room, actionTimestamp));
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId
                + " | Guest: " + guest.getFullName()
                + " | Room: " + room.getRoomNumber() + " (" + room.getRoomType() + ")"
                + " | Stay: " + stayPeriod
                + " | Status: " + getStatus()
                + " | Total: " + totalPrice
                + " | Policy: " + appliedPricingPolicyName;
    }
}
