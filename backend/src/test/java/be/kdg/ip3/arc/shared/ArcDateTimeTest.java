package be.kdg.ip3.arc.shared;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ArcDateTime Value Object")
class ArcDateTimeTest {

    @Nested
    @DisplayName("When creating ArcDateTime")
    class Creation {

        @Test
        @DisplayName("should create with now()")
        void shouldCreateWithNow() {
            // When
            ArcDateTime now = ArcDateTime.now();

            // Then
            assertNotNull(now);
            assertNotNull(now.dateTime());
        }

        @Test
        @DisplayName("should create with specific zone")
        void shouldCreateWithSpecificZone() {
            // When
            ArcDateTime utc = ArcDateTime.now(ZoneId.of("UTC"));

            // Then
            assertNotNull(utc);
        }

        @Test
        @DisplayName("should create from LocalDateTime")
        void shouldCreateFromLocalDateTime() {
            // Given
            LocalDateTime dateTime = LocalDateTime.of(2024, 1, 15, 10, 30);

            // When
            ArcDateTime arcDateTime = ArcDateTime.of(dateTime);

            // Then
            assertEquals(dateTime, arcDateTime.dateTime());
        }

        @Test
        @DisplayName("should reject null dateTime")
        void shouldRejectNullDateTime() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ArcDateTime(null));
        }
    }

    @Nested
    @DisplayName("When performing time operations")
    class TimeOperations {

        @Test
        @DisplayName("should add seconds")
        void shouldAddSeconds() {
            // Given
            LocalDateTime base = LocalDateTime.of(2024, 1, 15, 10, 0, 0);
            ArcDateTime arcDateTime = ArcDateTime.of(base);

            // When
            ArcDateTime result = ArcDateTime.addSeconds(arcDateTime, 30);

            // Then
            assertEquals(LocalDateTime.of(2024, 1, 15, 10, 0, 30), result.dateTime());
        }

        @Test
        @DisplayName("should add minutes")
        void shouldAddMinutes() {
            // Given
            LocalDateTime base = LocalDateTime.of(2024, 1, 15, 10, 0);
            ArcDateTime arcDateTime = ArcDateTime.of(base);

            // When
            ArcDateTime result = ArcDateTime.addMinutes(arcDateTime, 15);

            // Then
            assertEquals(LocalDateTime.of(2024, 1, 15, 10, 15), result.dateTime());
        }

        @Test
        @DisplayName("should handle negative additions")
        void shouldHandleNegativeAdditions() {
            // Given
            LocalDateTime base = LocalDateTime.of(2024, 1, 15, 10, 30);
            ArcDateTime arcDateTime = ArcDateTime.of(base);

            // When
            ArcDateTime result = ArcDateTime.addMinutes(arcDateTime, -15);

            // Then
            assertEquals(LocalDateTime.of(2024, 1, 15, 10, 15), result.dateTime());
        }
    }

    @Nested
    @DisplayName("When comparing times")
    class TimeComparison {

        @Test
        @DisplayName("should detect isAfter correctly")
        void shouldDetectIsAfterCorrectly() {
            // Given
            ArcDateTime earlier = ArcDateTime.of(LocalDateTime.of(2024, 1, 15, 10, 0));
            ArcDateTime later = ArcDateTime.of(LocalDateTime.of(2024, 1, 15, 11, 0));

            // Then
            assertTrue(ArcDateTime.isAfter(later, earlier));
            assertFalse(ArcDateTime.isAfter(earlier, later));
            assertFalse(ArcDateTime.isAfter(earlier, earlier));
        }

        @Test
        @DisplayName("should detect isBefore correctly")
        void shouldDetectIsBeforeCorrectly() {
            // Given
            ArcDateTime earlier = ArcDateTime.of(LocalDateTime.of(2024, 1, 15, 10, 0));
            ArcDateTime later = ArcDateTime.of(LocalDateTime.of(2024, 1, 15, 11, 0));

            // Then
            assertTrue(ArcDateTime.isBefore(earlier, later));
            assertFalse(ArcDateTime.isBefore(later, earlier));
            assertFalse(ArcDateTime.isBefore(earlier, earlier));
        }
    }

    @Nested
    @DisplayName("When checking equality")
    class Equality {

        @Test
        @DisplayName("should be equal for same dateTime")
        void shouldBeEqualForSameDateTime() {
            // Given
            LocalDateTime dateTime = LocalDateTime.of(2024, 1, 15, 10, 30);
            ArcDateTime dt1 = ArcDateTime.of(dateTime);
            ArcDateTime dt2 = ArcDateTime.of(dateTime);

            // Then
            assertEquals(dt1, dt2);
            assertEquals(dt1.hashCode(), dt2.hashCode());
        }

        @Test
        @DisplayName("should not be equal for different dateTime")
        void shouldNotBeEqualForDifferentDateTime() {
            // Given
            ArcDateTime dt1 = ArcDateTime.of(LocalDateTime.of(2024, 1, 15, 10, 0));
            ArcDateTime dt2 = ArcDateTime.of(LocalDateTime.of(2024, 1, 15, 11, 0));

            // Then
            assertNotEquals(dt1, dt2);
        }
    }

    @Nested
    @DisplayName("When converting to string")
    class ToStringConversion {

        @Test
        @DisplayName("should format correctly")
        void shouldFormatCorrectly() {
            // Given
            LocalDateTime dateTime = LocalDateTime.of(2024, 1, 15, 10, 30, 45);
            ArcDateTime arcDateTime = ArcDateTime.of(dateTime);

            // When
            String result = arcDateTime.toString();

            // Then
            assertEquals("2024-01-15T10:30:45", result);
        }
    }
}
