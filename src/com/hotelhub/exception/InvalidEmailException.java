package com.hotelhub.exception;

public class InvalidEmailException extends HotelHubException {
    public InvalidEmailException(String errorMessage) {
        super(errorMessage);
    }
}
