package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;

// Данные брони
public record Booking(String id, String roomId, LocalDateTime start, LocalDateTime end) {
    // Длительность брони
    public Duration duration() {
        return Duration.between(start, end);
    }
}
