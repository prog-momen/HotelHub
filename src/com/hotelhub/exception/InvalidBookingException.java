package com.hotelhub.exception;

public class InvalidBookingException extends HotelHubException {
    public InvalidBookingException(String errorMessage) {
        super(errorMessage);
    }
}
