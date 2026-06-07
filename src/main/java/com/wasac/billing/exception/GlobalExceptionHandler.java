package com.wasac.billing.exception;

import com.wasac.billing.util.ApiResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Object>> handleApiException(ApiException ex, HttpServletRequest request) {
        logClientError(ex.getHttpStatus(), ex.getMessage(), request, ex);
        return ErrorResponseFactory.fromApiException(ex, request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request
    ) {
        log.warn("Authentication failed for {}: invalid credentials", request.getRequestURI());
        return ErrorResponseFactory.build(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.UNAUTHORIZED,
                "Invalid email or password",
                null,
                request
        );
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<Object>> handleDisabled(DisabledException ex, HttpServletRequest request) {
        log.warn("Disabled account login attempt at {}", request.getRequestURI());
        return ErrorResponseFactory.build(
                HttpStatus.FORBIDDEN,
                ErrorCode.FORBIDDEN,
                "Your account is deactivated. Contact an administrator.",
                null,
                request
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Object>> handleAuthentication(
            AuthenticationException ex,
            HttpServletRequest request
    ) {
        log.warn("Authentication error at {}: {}", request.getRequestURI(), ex.getMessage());
        return ErrorResponseFactory.build(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.UNAUTHORIZED,
                "Authentication failed. Please sign in again.",
                null,
                request
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        log.warn("Access denied at {} for principal: {}", request.getRequestURI(), ex.getMessage());
        return ErrorResponseFactory.build(
                HttpStatus.FORBIDDEN,
                ErrorCode.FORBIDDEN,
                "You do not have permission to perform this action.",
                null,
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<String> errors = collectFieldErrors(ex);
        log.warn("Validation failed at {}: {}", request.getRequestURI(), errors);
        return ErrorResponseFactory.build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                "Validation failed",
                errors,
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String path = violation.getPropertyPath().toString();
            String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            errors.add(field + ": " + violation.getMessage());
        }
        log.warn("Constraint violation at {}: {}", request.getRequestURI(), errors);
        return ErrorResponseFactory.build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                "Validation failed",
                errors,
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        log.warn("Data integrity violation at {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        String message = resolveDataIntegrityMessage(ex);
        return ErrorResponseFactory.build(
                HttpStatus.CONFLICT,
                ErrorCode.CONFLICT,
                message,
                null,
                request
        );
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleEntityNotFound(
            EntityNotFoundException ex,
            HttpServletRequest request
    ) {
        log.warn("Entity not found at {}: {}", request.getRequestURI(), ex.getMessage());
        return ErrorResponseFactory.build(
                HttpStatus.NOT_FOUND,
                ErrorCode.RESOURCE_NOT_FOUND,
                "The requested resource was not found.",
                null,
                request
        );
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataAccess(
            DataAccessException ex,
            HttpServletRequest request
    ) {
        log.error("Database error at {}", request.getRequestURI(), ex);
        return ErrorResponseFactory.build(
                HttpStatus.SERVICE_UNAVAILABLE,
                ErrorCode.SERVICE_UNAVAILABLE,
                "A database error occurred. Please try again later.",
                null,
                request
        );
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiResponse<Object>> handleBadRequest(Exception ex, HttpServletRequest request) {
        String message = ex instanceof HttpMessageNotReadableException
                ? "Invalid request body"
                : safeMessage(ex.getMessage(), "Invalid request");
        log.warn("Bad request at {}: {}", request.getRequestURI(), message);
        return ErrorResponseFactory.build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                message,
                null,
                request
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        log.warn("Method not allowed at {}: {}", request.getRequestURI(), ex.getMethod());
        return ErrorResponseFactory.build(
                HttpStatus.METHOD_NOT_ALLOWED,
                ErrorCode.BAD_REQUEST,
                "This HTTP method is not supported for this endpoint.",
                null,
                request
        );
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(
            NoHandlerFoundException ex,
            HttpServletRequest request
    ) {
        return ErrorResponseFactory.build(
                HttpStatus.NOT_FOUND,
                ErrorCode.RESOURCE_NOT_FOUND,
                "The requested endpoint was not found.",
                null,
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGlobalException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        return ErrorResponseFactory.internalError(request);
    }

    private List<String> collectFieldErrors(MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = error instanceof FieldError fe ? fe.getField() : error.getObjectName();
            String errorMessage = error.getDefaultMessage();
            errors.add(fieldName + ": " + errorMessage);
        });
        return errors;
    }

    private String resolveDataIntegrityMessage(DataIntegrityViolationException ex) {
        String cause = ex.getMostSpecificCause().getMessage();
        if (cause == null) {
            return "This operation conflicts with existing data.";
        }
        String lower = cause.toLowerCase();
        if (lower.contains("email") || lower.contains("users_email")) {
            return "Email already exists.";
        }
        if (lower.contains("code") || lower.contains("resources_code")) {
            return "Resource code already exists.";
        }
        if (lower.contains("name") && lower.contains("department")) {
            return "Department name already exists.";
        }
        if (lower.contains("duplicate") || lower.contains("unique")) {
            return "This record already exists.";
        }
        return "This operation conflicts with existing data.";
    }

    private void logClientError(HttpStatus status, String message, HttpServletRequest request, Exception ex) {
        if (status.is5xxServerError()) {
            log.error("API error {} at {}: {}", status.value(), request.getRequestURI(), message, ex);
        } else {
            log.warn("API error {} at {}: {}", status.value(), request.getRequestURI(), message);
        }
    }

    private String safeMessage(String message, String fallback) {
        if (message == null || message.isBlank()) {
            return fallback;
        }
        if (message.length() > 200 || message.contains("Exception") || message.contains("jdbc")) {
            return fallback;
        }
        return message;
    }
}
