package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

public class BookingService {
    private static final Duration MIN_DURATION = Duration.ofMinutes(15);
    private static final Duration MAX_DURATION = Duration.ofHours(4);
    private final BookingRepository repo;

    public BookingService(BookingRepository repo) {
        this.repo = repo;
    }

    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("R1: конец должен быть позже начала");
        }
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("R2: duration must be between 15 minutes and 4 hours");
        }
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("R5: начало в прошлом");
        }
        Booking conflict = findConflict(room, start, end);
        if (conflict != null) {
            throw new IllegalArgumentException("R3: комната занята, бронь " + conflict.id());
        }
        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        return findConflict(room, start, end) == null;
    }

    private Booking findConflict(String room, LocalDateTime start, LocalDateTime end) {
        for (Booking booking : repo.findByRoom(room)) {
            if (overlaps(booking, start, end)) {
                return booking;
            }
        }
        return null;
    }

    boolean overlaps(Booking booking, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(booking.end()) && booking.start().isBefore(end);
    }

    public Optional<Booking> addShortestBooking(String room) {
        Booking shortest = null;
        for (Booking booking : repo.findByRoom(room)) {
            if (shortest == null || booking.duration().compareTo(shortest.duration()) < 0) {
                shortest = booking;
            }
        }
        return Optional.ofNullable(shortest);
    }
}
