package com.hotelhub.exception;

public abstract class HotelHubException extends RuntimeException {
    protected HotelHubException(String errorMessage) {
        super(errorMessage);
    }

    protected HotelHubException(String errorMessage, Throwable rootCause) {
        super(errorMessage, rootCause);
    }
}
