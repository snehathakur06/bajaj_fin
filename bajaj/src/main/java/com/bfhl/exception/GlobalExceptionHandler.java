package com.bfhl.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Centralised exception handler for the BFHL API.
 *
 * Returns structured error responses so the client always receives
 * meaningful feedback rather than a raw Spring error page.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ------------------------------------------------------------------
    // Bean-validation failures  (@Valid on the request body)
    // ------------------------------------------------------------------

    /**
     * Handles validation errors (e.g. missing "data" field).
     * Returns HTTP 400 with a map of field → error message.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex) {

        log.warn("Validation failed: {}", ex.getMessage());

        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        Map<String, Object> body = buildErrorBody(false, "Validation failed", fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    // ------------------------------------------------------------------
    // Malformed JSON / unreadable body
    // ------------------------------------------------------------------

    /**
     * Handles cases where the request body cannot be parsed at all
     * (e.g. invalid JSON syntax).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableMessage(
            HttpMessageNotReadableException ex) {

        log.warn("Unreadable request body: {}", ex.getMessage());

        Map<String, Object> body = buildErrorBody(false,
                "Request body is missing or malformed", null);
        return ResponseEntity.badRequest().body(body);
    }

    // ------------------------------------------------------------------
    // Catch-all for unexpected runtime exceptions
    // ------------------------------------------------------------------

    /**
     * Fallback handler for any unexpected server-side exception.
     * Returns HTTP 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        log.error("Unexpected error while processing request", ex);

        Map<String, Object> body = buildErrorBody(false,
                "An unexpected error occurred: " + ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private Map<String, Object> buildErrorBody(boolean success,
                                               String message,
                                               Object details) {
        Map<String, Object> body = new HashMap<>();
        body.put("is_success", success);
        body.put("message", message);
        if (details != null) {
            body.put("details", details);
        }
        return body;
    }
}
