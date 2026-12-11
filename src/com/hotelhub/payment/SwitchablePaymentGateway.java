package com.hotelhub.payment;

import com.hotelhub.model.value.Money;
import java.util.Objects;

public class SwitchablePaymentGateway implements PaymentGateway {
    private PaymentGateway activeGateway;

    public SwitchablePaymentGateway(PaymentGateway initialGateway) {
        this.activeGateway = Objects.requireNonNull(initialGateway, "Initial payment gateway is required.");
    }

    public void switchActiveGateway(PaymentGateway replacementGateway) {
        this.activeGateway = Objects.requireNonNull(replacementGateway, "Replacement payment gateway is required.");
    }

    public PaymentGateway getActiveGateway() {
        return activeGateway;
    }

    @Override
    public String getProviderName() {
        return activeGateway.getProviderName();
    }

    @Override
    public PaymentReceipt charge(Money amountToCharge, String bookingReference) {
        return activeGateway.charge(amountToCharge, bookingReference);
    }

    @Override
    public void refund(PaymentReceipt originalReceipt, Money refundAmount) {
        originalReceipt.refundThroughOriginalGateway(refundAmount);
    }
}
