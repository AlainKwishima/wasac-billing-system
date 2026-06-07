package com.wasac.billing.exception;

import org.springframework.http.HttpStatus;

public class AppValidationException extends ApiException {

    public AppValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, message);
    }
}
