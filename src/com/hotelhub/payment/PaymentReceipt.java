package com.hotelhub.payment;

import com.hotelhub.model.value.Money;
import java.util.Objects;

public final class PaymentReceipt {
    private final PaymentGateway gatewayUsed;
    private final String transactionId;
    private final Money chargedAmount;

    public PaymentReceipt(PaymentGateway gatewayUsed, String transactionId, Money chargedAmount) {
        this.gatewayUsed = Objects.requireNonNull(gatewayUsed, "Payment gateway is required.");
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("Transaction ID is required.");
        }
        this.transactionId = transactionId;
        this.chargedAmount = Objects.requireNonNull(chargedAmount, "Charged amount is required.");
    }

    public PaymentGateway getGatewayUsed() {
        return gatewayUsed;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Money getChargedAmount() {
        return chargedAmount;
    }

    public void refundThroughOriginalGateway(Money refundAmount) {
        gatewayUsed.refund(this, refundAmount);
    }

    @Override
    public String toString() {
        return gatewayUsed.getProviderName() + " [" + transactionId + ", " + chargedAmount + "]";
    }
}
