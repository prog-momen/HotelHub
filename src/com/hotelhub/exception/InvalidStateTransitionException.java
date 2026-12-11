package com.hotelhub.exception;

public class InvalidStateTransitionException extends HotelHubException {
    public InvalidStateTransitionException(String errorMessage) {
        super(errorMessage);
    }
}
