package com.hotelhub.model.booking;

import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.pricing.RefundPolicy;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ConfirmedBookingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public boolean occupiesSchedule() {
        return true;
    }

    @Override
    public boolean countsTowardMonthlyOccupancy() {
        return true;
    }

    @Override
    public void checkIn(
            Booking targetBooking,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        LocalDate scheduledCheckIn = targetBooking.getStayPeriod().getCheckInDate();
        if (!currentDate.equals(scheduledCheckIn)) {
            throw new InvalidStateTransitionException(
                    "Check-in for booking #" + targetBooking.getBookingId()
                            + " is only allowed on check-in date " + scheduledCheckIn
                            + " (current date: " + currentDate + ").");
        }
        targetBooking.getRoom().markOccupied();
        targetBooking.transitionTo(
                new CheckedInBookingState(),
                eventPublisher,
                actionTimestamp,
                "Guest checked into room " + targetBooking.getRoom().getRoomNumber());
    }

    @Override
    public Money cancel(
            Booking targetBooking,
            RefundPolicy refundPolicy,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        Money calculatedRefund = refundPolicy.calculateRefund(
                targetBooking.getTotalPrice(),
                targetBooking.getGuest().getMembershipLevel(),
                targetBooking.getStayPeriod().getCheckInDate(),
                currentDate);
        if (calculatedRefund.isPositive()) {
            targetBooking.getPaymentReceipt()
                    .orElseThrow(() -> new IllegalStateException("Confirmed booking is missing payment receipt."))
                    .refundThroughOriginalGateway(calculatedRefund);
        }
        targetBooking.recordRefund(calculatedRefund);
        targetBooking.transitionTo(
                new CancelledBookingState(),
                eventPublisher,
                actionTimestamp,
                "Confirmed booking cancelled; refund issued: " + calculatedRefund);
        return calculatedRefund;
    }

    @Override
    public void markNoShow(
            Booking targetBooking,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        LocalDate scheduledCheckIn = targetBooking.getStayPeriod().getCheckInDate();
        if (currentDate.isBefore(scheduledCheckIn)) {
            throw new InvalidStateTransitionException(
                    "Cannot mark booking #" + targetBooking.getBookingId()
                            + " as NO_SHOW before its check-in date (" + scheduledCheckIn + ").");
        }
        targetBooking.transitionTo(
                new NoShowBookingState(),
                eventPublisher,
                actionTimestamp,
                "Guest marked as NO_SHOW; no refund issued");
    }
}
