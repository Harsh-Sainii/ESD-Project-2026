package com.iiitb.erp.exception;

/** Mapped to HTTP 400. Thrown for invalid input / business-rule violations. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
