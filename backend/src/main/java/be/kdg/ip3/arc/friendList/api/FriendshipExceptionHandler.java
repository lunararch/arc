package be.kdg.ip3.arc.friendList.api;

import be.kdg.ip3.arc.friendList.exceptions.FriendRequestAlreadyExistsException;
import be.kdg.ip3.arc.friendList.exceptions.FriendshipNotFoundException;
import be.kdg.ip3.arc.friendList.exceptions.FriendshipUnauthorizedException;
import be.kdg.ip3.arc.friendList.exceptions.InvalidFriendshipOperationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class FriendshipExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(FriendshipExceptionHandler.class);

    @ExceptionHandler(FriendshipNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(FriendshipNotFoundException ex) {
        log.warn("Friendship not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(FriendRequestAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleAlreadyExists(FriendRequestAlreadyExistsException ex) {
        log.warn("Friend request already exists: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidFriendshipOperationException.class)
    public ResponseEntity<Map<String, String>> handleInvalidOperation(InvalidFriendshipOperationException ex) {
        log.warn("Invalid friendship operation: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(FriendshipUnauthorizedException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorized(FriendshipUnauthorizedException ex) {
        log.warn("Unauthorized friendship action: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Invalid argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
        log.warn("Invalid state: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}
