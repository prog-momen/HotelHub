package com.hotelhub.payment;

import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.model.value.Money;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import java.util.Objects;

public class GlobalPayGatewayAdapter implements PaymentGateway {
    private final GlobalPayGateway globalPayGateway;
    private final String apiToken;
    private final String currencyCode;

    public GlobalPayGatewayAdapter(GlobalPayGateway globalPayGateway, String apiToken, String currencyCode) {
        this.globalPayGateway = Objects.requireNonNull(globalPayGateway, "GlobalPay gateway is required.");
        if (apiToken == null || apiToken.isBlank()) {
            throw new IllegalArgumentException("API token is required.");
        }
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException("Currency code is required.");
        }
        this.apiToken = apiToken;
        this.currencyCode = currencyCode;
    }

    @Override
    public String getProviderName() {
        return "GlobalPay";
    }

    @Override
    public PaymentReceipt charge(Money amountToCharge, String bookingReference) {
        try {
            String transactionId = globalPayGateway.charge(
                    apiToken, amountToCharge.getAmount(), currencyCode, bookingReference);
            return new PaymentReceipt(this, transactionId, amountToCharge);
        } catch (GlobalPayException gatewayFailure) {
            String reason = amountToCharge.isPositive()
                    ? "GlobalPay declined payment: amount " + amountToCharge + " exceeds transaction limit of 3,000.00."
                    : "GlobalPay declined payment: amount must be greater than zero.";
            throw new PaymentDeclinedException(reason);
        }
    }

    @Override
    public void refund(PaymentReceipt originalReceipt, Money refundAmount) {
        try {
            globalPayGateway.refund(
                    apiToken, originalReceipt.getTransactionId(), refundAmount.getAmount());
        } catch (GlobalPayException gatewayFailure) {
            throw new PaymentDeclinedException("GlobalPay rejected the refund request.");
        }
    }
}
