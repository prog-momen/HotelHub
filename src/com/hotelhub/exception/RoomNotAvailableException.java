package com.hotelhub.exception;

public class RoomNotAvailableException extends HotelHubException {
    public RoomNotAvailableException(String errorMessage) {
        super(errorMessage);
    }
}
