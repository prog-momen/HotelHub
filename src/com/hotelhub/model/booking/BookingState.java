package com.hotelhub.model.booking;

import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.pricing.RefundPolicy;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface BookingState {
    BookingStatus getStatus();

    boolean occupiesSchedule();

    boolean countsTowardMonthlyOccupancy();

    void pay(
            Booking targetBooking,
            PaymentGateway paymentGateway,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp);

    void checkIn(
            Booking targetBooking,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp);

    void checkOut(
            Booking targetBooking,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp);

    Money cancel(
            Booking targetBooking,
            RefundPolicy refundPolicy,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp);

    void markNoShow(
            Booking targetBooking,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp);

    boolean isPendingForCreationUndo();
}
