package com.iiitb.erp.dto;

import java.time.LocalDateTime;

/** Body of every error the API returns, so the frontend can always show {@code message}. */
public record ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path);
    }
}
