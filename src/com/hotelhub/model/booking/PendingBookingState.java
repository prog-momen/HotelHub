package com.hotelhub.model.booking;

import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.payment.PaymentReceipt;
import com.hotelhub.pricing.RefundPolicy;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PendingBookingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.PENDING;
    }

    @Override
    public boolean occupiesSchedule() {
        return true;
    }

    @Override
    public void pay(
            Booking targetBooking,
            PaymentGateway paymentGateway,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        String bookingReference = "BOOKING-" + targetBooking.getBookingId();
        PaymentReceipt receipt = paymentGateway.charge(targetBooking.getTotalPrice(), bookingReference);
        targetBooking.recordPaymentReceipt(receipt);
        targetBooking.transitionTo(
                new ConfirmedBookingState(),
                eventPublisher,
                actionTimestamp,
                "Payment confirmed via " + receipt.getGatewayUsed().getProviderName()
                        + " (" + receipt.getTransactionId() + ")");
    }

    @Override
    public Money cancel(
            Booking targetBooking,
            RefundPolicy refundPolicy,
            LocalDate currentDate,
            BookingEventPublisher eventPublisher,
            LocalDateTime actionTimestamp) {
        targetBooking.transitionTo(
                new CancelledBookingState(),
                eventPublisher,
                actionTimestamp,
                "Unpaid booking cancelled; no refund required");
        return Money.ZERO;
    }

    @Override
    public boolean isPendingForCreationUndo() {
        return true;
    }
}
