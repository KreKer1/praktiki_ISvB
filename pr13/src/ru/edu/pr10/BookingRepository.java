package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

// Хранилище броней
public class BookingRepository {
    private final List<Booking> data = new ArrayList<>();

    // Сохранение брони
    public void save(Booking booking) {
        data.add(booking);
    }

    // Брони комнаты
    public List<Booking> findByRoom(String room) {
        List<Booking> found = new ArrayList<>();
        for (Booking booking : data) {
            if (booking.roomId().equals(room)) {
                found.add(booking);
            }
        }
        return found;
    }
}
