package ru.edu.pr10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class SelfCheck {
    private static int passed;
    private static int failed;

    private static void check(String name, boolean correct) {
        if (correct) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    // Фиксированное «сейчас» для воспроизводимых примеров из методички.
    private static final LocalDateTime NOW = LocalDateTime.parse("2026-10-01T00:00");

    private static boolean rejected(BookingService service, LocalDateTime start, LocalDateTime end, String rule) {
        try {
            service.book("Проверка", "А", start, end, NOW);
            return false;
        } catch (IllegalArgumentException error) {
            return error.getMessage().startsWith(rule + ":");
        }
    }

    private static void unitTests() {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        LocalDateTime start = NOW.plusHours(1);
        LocalDateTime end = start.plusHours(1);
        Booking first = new Booking("Б1", "А", start, end);
        check("Длительность записи", first.duration().toMinutes() == 60);
        check("Поля записи", first.id().equals("Б1") && first.roomId().equals("А")
                && first.start().equals(start) && first.end().equals(end));
        check("Раздельные интервалы", !service.overlaps(first, end.plusHours(1), end.plusHours(2)));
        check("Частичное пересечение", service.overlaps(first, start.plusMinutes(30), end.plusMinutes(30)));
        check("Касание", !service.overlaps(first, end, end.plusHours(1)));
        check("Вложение", service.overlaps(first, start.plusMinutes(10), end.minusMinutes(10)));
        check("Свободная комната", service.isAvailable("А", start, end));
        repo.save(first);
        check("Занятая комната", !service.isAvailable("А", start, end));
        check("Проверка доступности не меняет список", repo.findByRoom("А").size() == 1);
        Booking saved = service.book("Б2", "Б", start, end, NOW);
        check("Сохранение брони", repo.findByRoom("Б").contains(saved));
        check("Одинаковые границы", rejected(service, start, start, "R1"));
        check("14 минут", rejected(service, start, start.plusMinutes(14), "R2"));
        check("9 часов", rejected(service, start, start.plusHours(9), "R2"));
        check("15 минут", service.book("Б3", "В", start, start.plusMinutes(15), NOW) != null);
        check("Прежний максимум 8 часов", rejected(service, start, start.plusHours(8), "R2"));
        check("Начало в прошлом", rejected(service, NOW.minusHours(1), NOW, "R5"));
        check("Занятый интервал", rejected(service, start, end, "R3"));
        check("Следующая бронь встык", service.book("Б4", "А", end, end.plusHours(1), NOW) != null);

        check("Ровно 4 часа", service.book("Б5", "Г", start, start.plusHours(4), NOW) != null);
        check("4 часа 1 минута", rejected(service, start, start.plusMinutes(241), "R2"));
        check("В комнате нет броней", service.addShortestBooking("Пустая").isEmpty());
        Booking shortOne = service.book("Б6", "А", end.plusHours(2), end.plusHours(2).plusMinutes(20), NOW);
        service.book("Б7", "А", end.plusHours(3), end.plusHours(3).plusMinutes(20), NOW);
        check("Первая из двух коротких", service.addShortestBooking("А").orElseThrow().equals(shortOne));

        LocalDateTime evening = NOW.plusHours(16);
        Booking overnight = new Booking("Ночь", "Д", evening, NOW.plusDays(1));
        check("Длительность через полночь — 480 минут", overnight.duration().toMinutes() == 480);
        LocalDateTime later = evening.plusMinutes(15);
        check("Исходное время не изменилось", later.getMinute() == 15 && evening.getMinute() == 0);
    }

    private static void readCsv(Path path) throws IOException {
        BookingService service = new BookingService(new BookingRepository());
        int lineNumber = 0;
        for (String line : Files.readAllLines(path)) {
            lineNumber++;
            line = line.split("#", 2)[0].trim();
            if (line.isEmpty() || line.startsWith("room;")) {
                continue;
            }
            String[] fields = line.split(";", -1);
            if (fields.length < 3 || fields.length > 4 || fields[0].isBlank()) {
                check("CSV " + lineNumber + " — неверные поля", false);
                continue;
            }
            String actual = "OK";
            try {
                LocalDateTime start = LocalDateTime.parse(fields[1]);
                LocalDateTime end = LocalDateTime.parse(fields[2]);
                service.book("CSV-" + lineNumber, fields[0], start, end, NOW);
            } catch (DateTimeParseException error) {
                check("CSV " + lineNumber + " — неверная дата", false);
                continue;
            } catch (IllegalArgumentException error) {
                actual = "FAIL";
                System.out.println(error.getMessage());
            }
            if (fields.length == 4) {
                check("CSV " + lineNumber + " — " + actual, actual.equals(fields[3]));
            } else {
                System.out.println("CSV " + lineNumber + " — " + actual);
            }
        }
    }

    public static void main(String[] args) {
        unitTests();
        System.out.println("Unit: PASS=" + passed + ", FAIL=" + failed);
        String filename = "data/sample.csv";
        if (args.length > 0 && args[0].equals("--interactive")) {
            System.out.print("Путь к CSV: ");
            Scanner input = new Scanner(System.in);
            if (!input.hasNextLine()) {
                System.out.println("Путь не введён");
                System.exit(1);
            }
            filename = input.nextLine().trim();
        } else if (args.length > 0) {
            filename = args[0];
        }
        try {
            readCsv(Path.of(filename));
        } catch (IOException | IllegalArgumentException error) {
            check("Чтение файла " + filename + " (" + error.getMessage() + ")", false);
        }
        System.out.println("Итого: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
