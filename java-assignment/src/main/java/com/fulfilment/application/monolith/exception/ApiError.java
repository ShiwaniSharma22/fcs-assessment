package com.fulfilment.application.monolith.exception;

public class ApiError {

    private String exceptionType;
    private int code;
    private String error;

    public ApiError() {
    }

    public ApiError(String exceptionType, int code, String error) {
        this.exceptionType = exceptionType;
        this.code = code;
        this.error = error;
    }

    public String getExceptionType() {
        return exceptionType;
    }

    public int getCode() {
        return code;
    }

    public String getError() {
        return error;
    }
}
