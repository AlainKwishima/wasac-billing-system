package com.wasac.billing.exception;

import com.wasac.billing.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;

public final class ErrorResponseFactory {

    private static final String GENERIC_SERVER_MESSAGE =
            "An unexpected error occurred. Please try again later.";

    private ErrorResponseFactory() {}

    public static <T> ResponseEntity<ApiResponse<T>> build(
            HttpStatus status,
            ErrorCode errorCode,
            String message,
            List<String> errors,
            HttpServletRequest request
    ) {
        ApiResponse<T> body = ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .errorCode(errorCode.name())
                .status(status.value())
                .timestamp(Instant.now().toString())
                .path(request != null ? request.getRequestURI() : null)
                .build();
        return ResponseEntity.status(status).body(body);
    }

    public static <T> ResponseEntity<ApiResponse<T>> fromApiException(
            ApiException ex,
            HttpServletRequest request
    ) {
        return build(ex.getHttpStatus(), ex.getErrorCode(), ex.getMessage(), null, request);
    }

    public static <T> ResponseEntity<ApiResponse<T>> internalError(HttpServletRequest request) {
        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_ERROR,
                GENERIC_SERVER_MESSAGE,
                null,
                request
        );
    }

    public static ApiResponse<Object> errorBody(
            HttpStatus status,
            ErrorCode errorCode,
            String message,
            HttpServletRequest request
    ) {
        return ApiResponse.builder()
                .success(false)
                .message(message)
                .errorCode(errorCode.name())
                .status(status.value())
                .timestamp(Instant.now().toString())
                .path(request != null ? request.getRequestURI() : null)
                .build();
    }

    public static String sanitizeClientMessage(Exception ex) {
        if (ex instanceof ApiException apiEx) {
            return apiEx.getMessage();
        }
        return GENERIC_SERVER_MESSAGE;
    }
}
