package com.hotelhub.payment;

import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.model.value.Money;
import com.thirdparty.PayFastClient;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class PayFastGatewayAdapter implements PaymentGateway {
    private static final int STATUS_SUCCESS = 0;
    private static final Map<Integer, String> DECLINE_REASONS = Map.of(
            402, "Payment amount must be greater than zero.",
            451, "Amount exceeds PayFast transaction limit of 5,000.00.");

    private final PayFastClient payFastClient;
    private final String merchantKey;
    private final String currencyIso;
    private final AtomicLong receiptSequence = new AtomicLong(1);

    public PayFastGatewayAdapter(PayFastClient payFastClient, String merchantKey, String currencyIso) {
        this.payFastClient = Objects.requireNonNull(payFastClient, "PayFast client is required.");
        if (merchantKey == null || merchantKey.isBlank()) {
            throw new IllegalArgumentException("Merchant key is required.");
        }
        if (currencyIso == null || currencyIso.isBlank()) {
            throw new IllegalArgumentException("Currency ISO code is required.");
        }
        this.merchantKey = merchantKey;
        this.currencyIso = currencyIso;
    }

    @Override
    public String getProviderName() {
        return "PayFast";
    }

    @Override
    public PaymentReceipt charge(Money amountToCharge, String bookingReference) {
        long amountInCents = amountToCharge.toCents();
        int statusCode = payFastClient.makeTxn(merchantKey, amountInCents, currencyIso);
        if (statusCode != STATUS_SUCCESS) {
            String failureReason = DECLINE_REASONS.getOrDefault(
                    statusCode, "Payment was declined by PayFast.");
            throw new PaymentDeclinedException(failureReason);
        }
        String transactionId = "PF-" + bookingReference + "-" + receiptSequence.getAndIncrement();
        return new PaymentReceipt(this, transactionId, amountToCharge);
    }

    @Override
    public void refund(PaymentReceipt originalReceipt, Money refundAmount) {
        long refundInCents = refundAmount.toCents();
        int statusCode = payFastClient.reverseTxn(merchantKey, refundInCents);
        if (statusCode != STATUS_SUCCESS) {
            String failureReason = DECLINE_REASONS.getOrDefault(
                    statusCode, "Refund was rejected by PayFast.");
            throw new PaymentDeclinedException(failureReason);
        }
    }
}
