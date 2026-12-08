package ru.edu.pr12;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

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

    static int addEmailFallbackCount(NotificationResult result) {
        if (result.details().startsWith(NotificationService.FALLBACK)) {
            return 1;
        }
        return 0;
    }

    private static NotificationRequest request(ChannelType type, String recipient) {
        return new NotificationRequest(type, recipient, "Встреча");
    }

    // Почтовый канал принимает адрес, но возвращает ошибку самой отправки.
    private static class TestFactory extends ChannelFactory {
        int emailCalls;
        int smsCalls;

        @Override
        public NotificationChannel get(ChannelType type) {
            if (type == ChannelType.EMAIL) {
                emailCalls++;
                return new EmailChannel() {
                    @Override
                    public boolean supports(NotificationRequest request) {
                        return true;
                    }

                    @Override
                    public NotificationResult send(NotificationRequest request) {
                        return new NotificationResult(false, "Сбой отправки");
                    }
                };
            }
            if (type == ChannelType.SMS) {
                smsCalls++;
            }
            return super.get(type);
        }
    }

    private static void unitTests() {
        EmailChannel email = new EmailChannel();
        SmsChannel sms = new SmsChannel();
        InternalChannel internal = new InternalChannel();
        ChannelFactory factory = new ChannelFactory();
        NotificationService service = new NotificationService(factory);
        NotificationRequest letter = request(ChannelType.EMAIL, "user@example.com");
        NotificationRequest phone = request(ChannelType.SMS, "+79990000000");
        check("Поля запроса", letter.type() == ChannelType.EMAIL && letter.recipient().equals("user@example.com")
                && letter.message().equals("Встреча"));
        check("Почтовый адрес", email.supports(letter));
        check("Адрес без @", !email.supports(request(ChannelType.EMAIL, "user")));
        check("Отправка EMAIL", email.send(letter).success());
        check("Телефон с плюсом", sms.supports(phone));
        check("Телефон без плюса", !sms.supports(request(ChannelType.SMS, "89990000000")));
        check("Отправка SMS", sms.send(phone).success());
        check("Внутренний идентификатор", internal.supports(request(ChannelType.INTERNAL, "u-100")));
        check("Пустой идентификатор", !internal.supports(request(ChannelType.INTERNAL, "")));
        check("Фабрика EMAIL", factory.get(ChannelType.EMAIL) instanceof EmailChannel);
        check("Фабрика SMS", factory.get(ChannelType.SMS) instanceof SmsChannel);
        check("Фабрика INTERNAL", factory.get(ChannelType.INTERNAL) instanceof InternalChannel);
        NotificationResult direct = service.notify(letter);
        check("Сервис отправил EMAIL", direct.success());
        NotificationResult invalid = service.notify(request(ChannelType.SMS, "89990000000"));
        check("Неверный телефон", !invalid.success() && invalid.details().equals("invalid recipient"));
        check("Пустой INTERNAL", !service.notify(request(ChannelType.INTERNAL, "")).success());
        check("Канал не указан", !service.notify(request(null, "user")).success());
        check("Пустое сообщение", !service.notify(new NotificationRequest(ChannelType.EMAIL, "a@b", "")).success());

        TestFactory fake = new TestFactory();
        NotificationService withFake = new NotificationService(fake);
        NotificationResult retried = withFake.notify(request(ChannelType.EMAIL, "+79990000000"));
        check("Подмена фабрики", fake.emailCalls == 1);
        check("Успех SMS после отказа EMAIL", retried.success() && fake.smsCalls == 1);
        NotificationResult failedRetry = withFake.notify(letter);
        check("Неудача SMS без второго повтора", !failedRetry.success() && fake.smsCalls == 2 && fake.emailCalls == 2);
        check("Прямая отправка без переключения", addEmailFallbackCount(direct) == 0);
        int switches = addEmailFallbackCount(direct) + addEmailFallbackCount(retried) + addEmailFallbackCount(failedRetry);
        check("Два переключения в наборе", switches == 2);
        check("Номер вместо EMAIL", service.notify(request(ChannelType.EMAIL, "+79990000000")).success());
        check("Телефон с буквой", !sms.supports(request(ChannelType.SMS, "+7999000000x")));
    }

    private static void readCsv(Path path) throws IOException {
        int lineNumber = 0;
        int switches = 0;
        String expected = "";
        NotificationService service = new NotificationService(new ChannelFactory());
        for (String line : Files.readAllLines(path)) {
            lineNumber++;
            line = line.trim();
            if (line.startsWith("# expected=")) {
                expected = line.substring("# expected=".length());
                continue;
            }
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("type;")) {
                continue;
            }
            String[] fields = line.split(";", -1);
            if (fields.length != 3) {
                check("CSV " + lineNumber + " — неверные поля", false);
            } else {
                try {
                    ChannelType type = ChannelType.valueOf(fields[0]);
                    NotificationResult result = service.notify(new NotificationRequest(type, fields[1], fields[2]));
                    switches += addEmailFallbackCount(result);
                    String status = "FAIL";
                    if (result.success()) {
                        status = "OK";
                    }
                    String label = "CSV " + lineNumber + " — " + status + " (" + result.details() + ")";
                    if (expected.isEmpty()) {
                        System.out.println(label);
                    } else {
                        check(label, status.equals(expected));
                    }
                } catch (IllegalArgumentException error) {
                    check("CSV " + lineNumber + " — неизвестный канал: " + fields[0], false);
                }
            }
            expected = "";
        }
        System.out.println("Переключений EMAIL→SMS в CSV: " + switches);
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
