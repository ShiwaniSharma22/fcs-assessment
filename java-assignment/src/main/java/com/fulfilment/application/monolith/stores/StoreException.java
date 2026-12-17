package com.fulfilment.application.monolith.stores;

public class StoreException extends RuntimeException {

    public enum ErrorType {
        NOT_FOUND,
        INVALID_REQUEST
    }

    private final ErrorType errorType;

    public StoreException(ErrorType errorType, String message) {
        super(message);
        this.errorType = errorType;
    }

    public ErrorType getErrorType() {
        return errorType;
    }
}
