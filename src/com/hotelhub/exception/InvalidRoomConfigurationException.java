package com.hotelhub.exception;

public class InvalidRoomConfigurationException extends HotelHubException {
    public InvalidRoomConfigurationException(String errorMessage) {
        super(errorMessage);
    }

    public InvalidRoomConfigurationException(String errorMessage, Throwable rootCause) {
        super(errorMessage, rootCause);
    }
}
