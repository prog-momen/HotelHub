package com.hotelhub.payment;

import com.hotelhub.model.value.Money;

public interface PaymentGateway {
    String getProviderName();

    PaymentReceipt charge(Money amountToCharge, String bookingReference);

    void refund(PaymentReceipt originalReceipt, Money refundAmount);
}
