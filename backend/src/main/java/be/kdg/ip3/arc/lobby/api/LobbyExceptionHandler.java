package be.kdg.ip3.arc.lobby.api;

import be.kdg.ip3.arc.lobby.exceptions.InvalidLobbyStateException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyFullException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class LobbyExceptionHandler {

    Logger log = LoggerFactory.getLogger(LobbyExceptionHandler.class);


    @ExceptionHandler(LobbyNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(LobbyNotFoundException ex) {
        log.warn("Lobby not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(LobbyFullException.class)
    public ResponseEntity<Map<String, String>> handleLobbyFull(LobbyFullException ex) {
        log.warn("Lobby full: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidLobbyStateException.class)
    public ResponseEntity<Map<String, String>> handleInvalidState(InvalidLobbyStateException ex) {
        log.warn("Invalid lobby state: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorized(UnauthorizedException ex) {
        log.warn("Unauthorized action: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Invalid argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}
