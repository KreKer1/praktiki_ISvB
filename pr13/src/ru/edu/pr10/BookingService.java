package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalDate;

// Бронирование комнат
public class BookingService {
    private static final Duration MIN_DURATION = Duration.ofMinutes(10);
    private static final Duration MAX_DURATION = Duration.ofHours(8);
    private final BookingRepository repo;

    // Подключение хранилища
    public BookingService(BookingRepository repo) {
        this.repo = repo;
    }

    // Создание брони
    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("R1: конец должен быть позже начала");
        }
        Duration duration = Duration.between(start, end);
        // Вариант 21
        boolean tooShort = duration.compareTo(MIN_DURATION) < 0;
        boolean tooLong = duration.compareTo(MAX_DURATION) > 0;
        if (tooShort || tooLong) {
            throw new IllegalArgumentException("R2: duration must be between 10 minutes and 8 hours");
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

    // Проверка доступности
    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        return findConflict(room, start, end) == null;
    }

    // Поиск конфликта
    private Booking findConflict(String room, LocalDateTime start, LocalDateTime end) {
        for (Booking booking : repo.findByRoom(room)) {
            if (overlaps(booking, start, end)) {
                return booking;
            }
        }
        return null;
    }

    // Пересечение интервалов
    boolean overlaps(Booking booking, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(booking.end()) && booking.start().isBefore(end);
    }

    // Переход через полночь не меняет дату начала брони.
    public int addBookingsCount(String room, LocalDate date) {
        int count = 0;
        for (Booking booking : repo.findByRoom(room)) {
            if (booking.start().toLocalDate().equals(date)) {
                count++;
            }
        }
        return count;
    }
}
