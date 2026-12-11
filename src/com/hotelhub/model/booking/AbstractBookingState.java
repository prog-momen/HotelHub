package com.hotelhub.model.booking;

import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.pricing.RefundPolicy;
import java.time.LocalDate;
import java.time.LocalDateTime;

public abstract class AbstractBookingState implements BookingState {
    @Override
    public boolean occupiesSchedule() {
        return false;
    }

    @Override
    public boolean countsTowardMonthlyOccupancy() {
        return false;
    }

    @Override
    public void pay(
            Booking targetBooking,
            PaymentGateway paymentGateway,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        throw new InvalidStateTransitionException(
                "Payment is not allowed while booking #" + targetBooking.getBookingId()
                        + " is in state " + getStatus() + ".");
    }

    @Override
    public void checkIn(
            Booking targetBooking,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        throw new InvalidStateTransitionException(
                "Check-in is not allowed while booking #" + targetBooking.getBookingId()
                        + " is in state " + getStatus() + ".");
    }

    @Override
    public void checkOut(
            Booking targetBooking,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        throw new InvalidStateTransitionException(
                "Check-out is not allowed while booking #" + targetBooking.getBookingId()
                        + " is in state " + getStatus() + ".");
    }

    @Override
    public Money cancel(
            Booking targetBooking,
            RefundPolicy refundPolicy,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        throw new InvalidStateTransitionException(
                "Cancellation is not allowed while booking #" + targetBooking.getBookingId()
                        + " is in state " + getStatus() + ".");
    }

    @Override
    public void markNoShow(
            Booking targetBooking,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        throw new InvalidStateTransitionException(
                "Marking no-show is not allowed while booking #" + targetBooking.getBookingId()
                        + " is in state " + getStatus() + ".");
    }

    @Override
    public boolean isPendingForCreationUndo() {
        return false;
    }
}
