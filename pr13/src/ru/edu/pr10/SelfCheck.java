package ru.edu.pr10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;

// Проверки бронирования
public class SelfCheck {
    private static int passed;
    private static int failed;
    private static final LocalDateTime NOW = LocalDateTime.parse("2026-10-01T00:00");

    // Успешная проверка
    private static void pass(String name) {
        passed++;
        System.out.println("PASS " + name);
    }

    // Ошибка проверки
    private static void fail(String name) {
        failed++;
        System.out.println("FAIL " + name);
    }

    // Сверка результата
    private static void check(String name, boolean correct) {
        if (correct) {
            pass(name);
        } else {
            fail(name);
        }
    }

    // Проверка брони
    private static void unitTests() {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        LocalDateTime start = NOW.withHour(10);
        LocalDateTime end = start.plusHours(1);
        Booking first = new Booking("Б1", "А", start, end);
        repo.save(first);

        try {
            check("Длительность записи", first.duration().toMinutes() == 60);
        } catch (Exception error) {
            fail("Длительность записи — " + error.getMessage());
        }

        try {
            boolean sameRoom = first.roomId().equals("А");
            boolean sameTime = first.start().equals(start) && first.end().equals(end);
            check("Поля записи", first.id().equals("Б1") && sameRoom && sameTime);
        } catch (Exception error) {
            fail("Поля записи — " + error.getMessage());
        }

        try {
            boolean overlap = service.overlaps(first, end.plusHours(1), end.plusHours(2));
            check("Раздельные интервалы", !overlap);
        } catch (Exception error) {
            fail("Раздельные интервалы — " + error.getMessage());
        }

        try {
            boolean overlap = service.overlaps(first, start.plusMinutes(30), end.plusMinutes(30));
            check("Частичное пересечение", overlap);
        } catch (Exception error) {
            fail("Частичное пересечение — " + error.getMessage());
        }

        try {
            boolean overlap = service.overlaps(first, end, end.plusHours(1));
            System.out.println("//--------------------------------------");
            System.out.println("overlaps = " + overlap);
            check("Касание", !overlap);
        } catch (Exception error) {
            fail("Касание — " + error.getMessage());
        }

        try {
            boolean overlap = service.overlaps(first, start.plusMinutes(10), end.minusMinutes(10));
            check("Вложение", overlap);
        } catch (Exception error) {
            fail("Вложение — " + error.getMessage());
        }

        try {
            check("Свободная комната", service.isAvailable("Б", start, end));
        } catch (Exception error) {
            fail("Свободная комната — " + error.getMessage());
        }

        try {
            check("Занятая комната", !service.isAvailable("А", start, end));
        } catch (Exception error) {
            fail("Занятая комната — " + error.getMessage());
        }

        try {
            int before = repo.findByRoom("А").size();
            service.isAvailable("А", start, end);
            int after = repo.findByRoom("А").size();
            check("Поиск не меняет список", before == after);
        } catch (Exception error) {
            fail("Поиск не меняет список — " + error.getMessage());
        }

        try {
            Booking saved = service.book("Б2", "Б", start, end, NOW);
            check("Сохранение брони", repo.findByRoom("Б").contains(saved));
        } catch (Exception error) {
            fail("Сохранение брони — " + error.getMessage());
        }

        try {
            service.book("Тест", "В", start, start, NOW);
            fail("Одинаковые границы — ошибки нет");
        } catch (IllegalArgumentException error) {
            check("Одинаковые границы", error.getMessage().startsWith("R1:"));
        } catch (Exception error) {
            fail("Одинаковые границы — " + error.getMessage());
        }

        try {
            service.book("Тест", "В", start, start.plusMinutes(9), NOW);
            fail("9 минут — ошибки нет");
        } catch (IllegalArgumentException error) {
            check("9 минут", error.getMessage().startsWith("R2:"));
        } catch (Exception error) {
            fail("9 минут — " + error.getMessage());
        }

        try {
            service.book("Тест", "В", start, start.plusHours(9), NOW);
            fail("9 часов — ошибки нет");
        } catch (IllegalArgumentException error) {
            check("9 часов", error.getMessage().startsWith("R2:"));
        } catch (Exception error) {
            fail("9 часов — " + error.getMessage());
        }

        try {
            Booking saved = service.book("Тест", "В", start, start.plusMinutes(15), NOW);
            check("15 минут", saved != null);
        } catch (Exception error) {
            fail("15 минут — " + error.getMessage());
        }

        try {
            check("Ровно 8 часов", service.book("Б8", "Г", start, start.plusHours(8), NOW) != null);
        } catch (Exception error) {
            fail("Ровно 8 часов — " + error.getMessage());
        }

        try {
            service.book("Тест", "Г", NOW.minusHours(1), NOW, NOW);
            fail("Начало в прошлом — ошибки нет");
        } catch (IllegalArgumentException error) {
            check("Начало в прошлом", error.getMessage().startsWith("R5:"));
        } catch (Exception error) {
            fail("Начало в прошлом — " + error.getMessage());
        }

        try {
            service.book("Тест", "А", start, end, NOW);
            fail("Занятый интервал — ошибки нет");
        } catch (IllegalArgumentException error) {
            check("Занятый интервал", error.getMessage().startsWith("R3:"));
        } catch (Exception error) {
            fail("Занятый интервал — " + error.getMessage());
        }

        try {
            Booking next = service.book("Б4", "А", end, end.plusHours(1), NOW);
            check("Следующая бронь встык", next != null);
        } catch (Exception error) {
            fail("Следующая бронь встык — " + error.getMessage());
        }

        // Вариант 21
        LocalDate day = NOW.toLocalDate();
        LocalDateTime nine = NOW.plusHours(9);
        try {
            service.book("М1", "М", nine, nine.plusMinutes(10), NOW);
            check("10 минут включительно", service.addBookingsCount("М", day) == 1);
            service.book("М2", "М", nine.plusMinutes(10), nine.plusMinutes(24), NOW);
            check("14 минут и касание", service.addBookingsCount("М", day) == 2);
            service.book("Н1", "М", NOW.plusHours(23), NOW.plusHours(25), NOW);
            check("Переход через полночь", service.addBookingsCount("М", day) == 3
                    && service.addBookingsCount("М", day.plusDays(1)) == 0);
            check("Другая комната", service.addBookingsCount("Г", day) == 1);
            check("Нет записей", service.addBookingsCount("Нет", day) == 0);
            check("Чтение без изменений", repo.findByRoom("М").size() == 3);
        } catch (Exception error) {
            fail("Подсчёт броней — " + error.getMessage());
        }
        for (long seconds : new long[]{599, 28801}) {
            try {
                service.book("Граница", "Свободная", nine, nine.plusSeconds(seconds), NOW);
                fail("Принята неверная длительность " + seconds);
            } catch (IllegalArgumentException error) {
                check("R2, секунд: " + seconds, error.getMessage().equals(
                        "R2: duration must be between 10 minutes and 8 hours"));
            }
        }

        try {
            LocalDateTime evening = NOW.plusHours(16);
            Booking overnight = new Booking("Ночь", "Д", evening, NOW.plusDays(1));
            check("Длительность через полночь — 480 минут", overnight.duration().toMinutes() == 480);
        } catch (Exception error) {
            fail("Длительность через полночь — 480 минут — " + error.getMessage());
        }

        try {
            LocalDateTime evening = NOW.plusHours(16);
            LocalDateTime later = evening.plusMinutes(15);
            check("Исходное время не изменилось", later.getMinute() == 15 && evening.getMinute() == 0);
        } catch (Exception error) {
            fail("Исходное время не изменилось — " + error.getMessage());
        }
    }

    // Чтение файла
    private static void readCsv(Path path) throws IOException {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        int row = 0;
        for (String line : Files.readAllLines(path)) {
            row++;
            line = line.split("#", 2)[0].trim();
            if (line.isEmpty() || line.startsWith("room;")) {
                continue;
            }
            String label = "CSV " + row;
            String[] fields = line.split(";", -1);
            if (fields.length < 3 || fields.length > 4 || fields[0].isBlank()) {
                fail(label + " — неверные поля");
                continue;
            }

            String actual = "OK";
            try {
                String room = fields[0];
                LocalDateTime start = LocalDateTime.parse(fields[1]);
                LocalDateTime end = LocalDateTime.parse(fields[2]);
                service.book("CSV-" + row, room, start, end, NOW);
            } catch (DateTimeParseException error) {
                fail(label + " — неверная дата");
                continue;
            } catch (IllegalArgumentException error) {
                actual = "FAIL";
                System.out.println(error.getMessage());
            }

            if (fields.length == 4) {
                check(label + " — " + actual, actual.equals(fields[3]));
            } else {
                System.out.println(label + " — " + actual);
            }
        }
    }

    // Запуск проверок
    public static void main(String[] args) {
        unitTests();
        System.out.println("Unit: PASS=" + passed + ", FAIL=" + failed);

        Path path = Path.of("data", "sample.csv");
        if (!Files.exists(path)) {
            path = Path.of("pr13", "data", "sample.csv");
        }
        try {
            if (args.length > 0) {
                if (args[0].equals("--interactive")) {
                    System.out.print("Путь к CSV: ");
                    Scanner input = new Scanner(System.in);
                    path = Path.of(input.nextLine().trim());
                } else {
                    path = Path.of(args[0]);
                }
            }
            readCsv(path);
        } catch (Exception error) {
            fail("Чтение CSV — " + error.getMessage());
        }

        System.out.println("Итого: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
