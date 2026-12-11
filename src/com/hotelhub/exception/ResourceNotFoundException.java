package com.hotelhub.exception;

public class ResourceNotFoundException extends HotelHubException {
    public ResourceNotFoundException(String errorMessage) {
        super(errorMessage);
    }
}
