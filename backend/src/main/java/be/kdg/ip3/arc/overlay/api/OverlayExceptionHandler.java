package be.kdg.ip3.arc.overlay.api;

import be.kdg.ip3.arc.overlay.exceptions.InvalidOverlayStateException;
import be.kdg.ip3.arc.overlay.exceptions.OverlaySessionNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.Map;


@RestControllerAdvice(basePackages = "be.kdg.ip3.arc.overlay")
public class OverlayExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(OverlayExceptionHandler.class);

    @ExceptionHandler(OverlaySessionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSessionNotFound(OverlaySessionNotFoundException ex) {
        log.warn("Overlay session not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(createErrorResponse("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(InvalidOverlayStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidState(InvalidOverlayStateException ex) {
        log.warn("Invalid overlay state: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(createErrorResponse("INVALID_STATE", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        log.warn("Illegal state in overlay operation: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(createErrorResponse("ILLEGAL_STATE", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Invalid argument in overlay operation: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse("INVALID_ARGUMENT", ex.getMessage()));
    }

    @ExceptionHandler(DateTimeException.class)
    public ResponseEntity<Map<String, Object>> handleDateTimeException(DateTimeException ex) {
        log.warn("Invalid timezone: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse("INVALID_TIMEZONE", "Invalid timezone specified: " + ex.getMessage()));
    }

    private Map<String, Object> createErrorResponse(String code, String message) {
        return Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "code", code,
                "message", message
        );
    }
}
