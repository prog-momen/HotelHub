package com.hotelhub.exception;

public class PaymentDeclinedException extends HotelHubException {
    public PaymentDeclinedException(String errorMessage) {
        super(errorMessage);
    }

    public PaymentDeclinedException(String errorMessage, Throwable rootCause) {
        super(errorMessage, rootCause);
    }
}
