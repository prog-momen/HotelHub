package com.hotelhub.exception;

public class UndoNotAllowedException extends HotelHubException {
    public UndoNotAllowedException(String errorMessage) {
        super(errorMessage);
    }
}
