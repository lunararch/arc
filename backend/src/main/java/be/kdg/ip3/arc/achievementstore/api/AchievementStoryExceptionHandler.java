package be.kdg.ip3.arc.achievementstore.api;

import be.kdg.ip3.arc.achievementstore.exceptions.StoreItemNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class AchievementStoryExceptionHandler {
    @ExceptionHandler(StoreItemNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleItemNotFound(StoreItemNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "error", "ITEM_NOT_FOUND",
                "message", e.getMessage(),
                "itemId", e.getItemId()
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "error", "BAD_REQUEST",
                "message", e.getMessage()
        ));
    }
}
