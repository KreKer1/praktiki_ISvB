package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

// Проверяет импорт
public class SelfCheck {
    private static final String HEADER = "inn;name;email";
    private static final String INN = "1234567890";
    private static final String FIRST = INN + ";Иван;ivan@example.com";
    private static final String SECOND = "123456789012;Анна;anna@example.com";
    private static final String THIRD = "9876543210;Пётр;petr@example.com";
    private int passed = 0;
    private int failed = 0;

    // Выбирает режим
    public static void main(String[] args) throws IOException {
        SelfCheck selfCheck = new SelfCheck();
        if (args.length == 0) {
            selfCheck.runUnitChecks();
            int csvFailures = runDataDriven(Path.of("data", "sample.csv"));
            if (selfCheck.failed + csvFailures > 0) {
                System.exit(1);
            }
        } else if (args.length == 1 && args[0].equals("--interactive")) {
            runInteractive();
        } else if (args.length == 2 && args[0].equals("--data")) {
            int csvFailures = runDataDriven(Path.of(args[1]));
            if (csvFailures > 0) {
                System.exit(1);
            }
        } else if (args.length == 2 && args[0].equals("--import")) {
            ClientImporter importer = new ClientImporter(new ClientRepository());
            printResult(importer.importFile(Path.of(args[1])));
        } else {
            throw new IllegalArgumentException(
                    "Запуск без аргументов, --data <путь>, --import <путь> или --interactive");
        }
    }

    // Запускает тесты
    private void runUnitChecks() {
        System.out.println("SelfCheck · ПР11 · вариант 21");
        checkParser();
        checkValidator();
        checkImporter();
        checkResult();
        checkVariant();
        System.out.println("Unit: " + passed + "/" + (passed + failed) + " PASS");
    }

    // Проверяет парсер
    private void checkParser() {
        ClientCsvParser parser = new ClientCsvParser();

        try {
            ClientDraft expected = new ClientDraft(INN, "Иван", "ivan@example.com");
            ClientDraft actual = parser.parse(FIRST, 1);
            if (expected.equals(actual)) {
                System.out.println("PASS 01  парсер разбирает три поля");
                passed++;
            } else {
                System.out.println("FAIL 01  парсер разбирает три поля");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 01  парсер разбирает три поля — " + error.getMessage());
            failed++;
        }

        // При четырёх полях ожидаем исключение и проверяем его сообщение.
        System.out.println("-----------------------------");
        try {
            parser.parse("1234567890;Иван;ivan@mail.ru;extra", 2);
            System.out.println("FAIL 02  парсер отклоняет четыре поля — исключения не было");
            failed++;
        } catch (IllegalArgumentException error) {
            if ("строка 2: ожидается 3 поля, получено 4".equals(error.getMessage())) {
                System.out.println("PASS 02  парсер отклоняет четыре поля");
                System.out.println(error.getClass().getSimpleName() + ": " + error.getMessage());
                passed++;
            } else {
                System.out.println("FAIL 02  парсер отклоняет четыре поля — " + error.getMessage());
                failed++;
            }
            System.out.println("-----------------------------");
        } catch (Exception error) {
            System.out.println("FAIL 02  парсер отклоняет четыре поля — " + error.getMessage());
            failed++;
        }

        try {
            if (parser.parse("", 3) == null) {
                System.out.println("PASS 03  парсер пропускает пустую строку");
                passed++;
            } else {
                System.out.println("FAIL 03  парсер пропускает пустую строку");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 03  парсер пропускает пустую строку — " + error.getMessage());
            failed++;
        }
    }

    // Проверяет валидатор
    private void checkValidator() {
        ClientValidator validator = new ClientValidator();

        try {
            ClientDraft draft = new ClientDraft(INN, "Иван", "a@b");
            List<String> errors = validator.validate(draft);
            if (errors.isEmpty()) {
                System.out.println("PASS 04  ИНН из 10 цифр допустим");
                passed++;
            } else {
                System.out.println("FAIL 04  ИНН из 10 цифр допустим");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 04  ИНН из 10 цифр допустим — " + error.getMessage());
            failed++;
        }

        try {
            ClientDraft draft = new ClientDraft("123456789012", "Иван", "a@b");
            List<String> errors = validator.validate(draft);
            if (errors.isEmpty()) {
                System.out.println("PASS 05  ИНН из 12 цифр допустим");
                passed++;
            } else {
                System.out.println("FAIL 05  ИНН из 12 цифр допустим");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 05  ИНН из 12 цифр допустим — " + error.getMessage());
            failed++;
        }

        try {
            ClientDraft draft = new ClientDraft("12345678901", "Иван", "a@b");
            List<String> errors = validator.validate(draft);
            if (errors.contains("ИНН должен содержать 10 или 12 цифр")) {
                System.out.println("PASS 06  ИНН из 11 цифр отклонён");
                passed++;
            } else {
                System.out.println("FAIL 06  ИНН из 11 цифр отклонён");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 06  ИНН из 11 цифр отклонён — " + error.getMessage());
            failed++;
        }

        try {
            ClientDraft draft = new ClientDraft("12345abc90", "Иван", "a@b");
            List<String> errors = validator.validate(draft);
            if (errors.contains("ИНН должен содержать только цифры")) {
                System.out.println("PASS 07  буквы в ИНН отклонены");
                passed++;
            } else {
                System.out.println("FAIL 07  буквы в ИНН отклонены");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 07  буквы в ИНН отклонены — " + error.getMessage());
            failed++;
        }

        try {
            ClientDraft draft = new ClientDraft(INN, "Иван", "ivan@example.com");
            List<String> errors = validator.validate(draft);
            if (errors.isEmpty()) {
                System.out.println("PASS 08  email с одним @ допустим");
                passed++;
            } else {
                System.out.println("FAIL 08  email с одним @ допустим");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 08  email с одним @ допустим — " + error.getMessage());
            failed++;
        }

        try {
            ClientDraft draft = new ClientDraft(INN, "Иван", "ab");
            List<String> errors = validator.validate(draft);
            if (errors.contains("email должен содержать @")) {
                System.out.println("PASS 09  email без @ отклонён");
                passed++;
            } else {
                System.out.println("FAIL 09  email без @ отклонён");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 09  email без @ отклонён — " + error.getMessage());
            failed++;
        }

        try {
            ClientDraft draft = new ClientDraft(INN, "Иван", "@b");
            List<String> errors = validator.validate(draft);
            if (errors.contains("email: пустая левая часть")) {
                System.out.println("PASS 10  email без левой части отклонён");
                passed++;
            } else {
                System.out.println("FAIL 10  email без левой части отклонён");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 10  email без левой части отклонён — " + error.getMessage());
            failed++;
        }
    }

    // Проверяет импортёр
    private void checkImporter() {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);

        try {
            ImportResult result = importExamples(importer, HEADER, FIRST, SECOND, THIRD);
            if (result.accepted() == 3 && result.rejected() == 0) {
                System.out.println("PASS 11  три корректные строки приняты");
                passed++;
            } else {
                System.out.println("FAIL 11  три корректные строки приняты");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 11  три корректные строки приняты — " + error.getMessage());
            failed++;
        }

        try {
            ImportResult result = importExamples(new ClientImporter(new ClientRepository()), HEADER, "bad", "123;Имя;a@b", SECOND);
            List<ImportError> errors = result.errors();
            if (result.accepted() == 1 && result.rejected() == 2
                    && errors.get(0).lineNumber() == 2 && errors.get(1).lineNumber() == 3) {
                System.out.println("PASS 12  две ошибки записаны, следующая строка принята");
                passed++;
            } else {
                System.out.println("FAIL 12  две ошибки записаны, следующая строка принята");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 12  две ошибки записаны, следующая строка принята — " + error.getMessage());
            failed++;
        }

        try {
            Path folder = Files.createTempDirectory("pr11-missing-");
            boolean rejected = false;
            try {
                importer.importFile(folder.resolve("missing.csv"));
            } catch (IOException error) {
                rejected = true;
            } finally {
                Files.delete(folder);
            }
            if (rejected) {
                System.out.println("PASS 13  отсутствующий файл даёт IOException");
                passed++;
            } else {
                System.out.println("FAIL 13  отсутствующий файл даёт IOException — исключения не было");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 13  отсутствующий файл даёт IOException — " + error.getMessage());
            failed++;
        }

        try {
            ImportResult result = importExamples(new ClientImporter(new ClientRepository()), HEADER, FIRST, SECOND);
            if (result.accepted() == 2 && result.rejected() == 0) {
                System.out.println("PASS 14  заголовок пропущен");
                passed++;
            } else {
                System.out.println("FAIL 14  заголовок пропущен");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 14  заголовок пропущен — " + error.getMessage());
            failed++;
        }

        try {
            repository = new ClientRepository();
            importer = new ClientImporter(repository);
            ImportResult result = importExamples(importer, HEADER, FIRST,
                    INN + ";Новое имя;new@example.com");
            Client expected = new Client(INN, "Иван", "ivan@example.com");
            Client actual = repository.findByInn(INN);
            if (result.accepted() == 1 && result.rejected() == 0 && expected.equals(actual)) {
                System.out.println("PASS 15  дубликат не меняет карточку");
                passed++;
            } else {
                System.out.println("FAIL 15  дубликат не меняет карточку");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 15  дубликат не меняет карточку — " + error.getMessage());
            failed++;
        }

        try {
            ImportResult result = importExamples(new ClientImporter(new ClientRepository()), HEADER, "", "  ", "# комментарий", FIRST);
            if (result.accepted() == 1 && result.rejected() == 0) {
                System.out.println("PASS 16  пустые строки и комментарии пропущены");
                passed++;
            } else {
                System.out.println("FAIL 16  пустые строки и комментарии пропущены");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 16  пустые строки и комментарии пропущены — " + error.getMessage());
            failed++;
        }
    }

    // Проверяет итоги
    private void checkResult() {
        try {
            ImportResult result = new ImportResult();
            for (int i = 0; i < 5; i++) {
                result.addAccepted();
            }
            result.addError(new ImportError(6, "ошибка"));
            result.addError(new ImportError(7, "ошибка"));
            if (result.accepted() == 5 && result.rejected() == 2) {
                System.out.println("PASS 17  результат считает принятые и отклонённые строки");
                passed++;
            } else {
                System.out.println("FAIL 17  результат считает принятые и отклонённые строки");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 17  результат считает принятые и отклонённые строки — " + error.getMessage());
            failed++;
        }

        try {
            ClientImporter importer = new ClientImporter(new ClientRepository());
            ImportResult result = importExamples(importer, HEADER, "bad");
            ImportError error = result.errors().get(0);
            if (error.toString().equals("строка 2: ожидается 3 поля, получено 1")) {
                System.out.println("PASS 18  сообщение содержит номер строки и причину");
                passed++;
            } else {
                System.out.println("FAIL 18  сообщение содержит номер строки и причину");
                failed++;
            }
        } catch (Exception error) {
            System.out.println("FAIL 18  сообщение содержит номер строки и причину — " + error.getMessage());
            failed++;
        }
    }

    // Проверяет пропуски дубликатов
    private void checkVariant() {
        try {
            ClientRepository repo = new ClientRepository();
            ClientImporter importer = new ClientImporter(repo);
            ImportResult initial = importExamples(importer, HEADER, FIRST, SECOND);
            verify("21Б: уникальные ИНН", importer.addSkippedDuplicates(initial).isEmpty());
            ImportResult r = importExamples(importer, HEADER, SECOND, FIRST, FIRST, THIRD, "bad");
            verify("21А: одна новая карточка", r.accepted() == 1 && repo.findByInn("9876543210") != null);
            verify("21А: только ошибка формата", r.rejected() == 1 && r.errors().get(0).lineNumber() == 6);
            List<String> ids = importer.addSkippedDuplicates(r);
            verify("21Б: порядок и кратность", ids.equals(List.of("123456789012", INN, INN)));
            try {
                ids.clear();
                verify("21Б: защита списка", false);
            } catch (UnsupportedOperationException expected) {
                verify("21Б: защита списка", r.skippedDuplicates().size() == 3);
            }
            ImportResult same = importExamples(new ClientImporter(new ClientRepository()),
                    HEADER, FIRST, INN + ";Другое имя;new@b", SECOND);
            verify("21А: повтор в том же файле", same.skippedDuplicates().equals(List.of(INN))
                    && same.accepted() == 2 && same.rejected() == 0);
            ImportResult invalid = importExamples(importer, HEADER, INN + ";Ошибка;bad");
            verify("21А: валидация до поиска", invalid.rejected() == 1 && invalid.skippedDuplicates().isEmpty());
            verify("Сбой чтения отменяет запись", failedFileKeepsRepository());
        } catch (IOException error) {
            verify("Чтение тестового файла — " + error.getMessage(), false);
        }
    }

    private void verify(String name, boolean ok) {
        if (ok) passed++;
        else failed++;
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }

    // Проверяет CSV
    private static int runDataDriven(Path sample) {
        List<String> rows;
        try {
            rows = Files.readAllLines(sample, StandardCharsets.UTF_8);
        } catch (IOException error) {
            System.out.println("FAIL CSV — " + error.getMessage());
            return 1;
        }
        if (rows.isEmpty() || !rows.get(0).equals(HEADER + ";expected")) {
            System.out.println("FAIL CSV — ожидается заголовок inn;name;email;expected");
            return 1;
        }

        List<String> inputRows = new ArrayList<>();
        inputRows.add(HEADER);
        // Индекс в массиве совпадает с индексом строки в исходном CSV.
        String[] expected = new String[rows.size()];
        for (int i = 1; i < rows.size(); i++) {
            String row = rows.get(i);
            if (row.isBlank() || row.startsWith("#")) {
                inputRows.add(row);
                continue;
            }
            int cut = row.lastIndexOf(';');
            if (cut < 0) {
                System.out.println("FAIL CSV — нет колонки expected в строке " + (i + 1));
                return 1;
            }
            inputRows.add(row.substring(0, cut));
            expected[i] = row.substring(cut + 1);
        }

        ClientImporter importer = new ClientImporter(new ClientRepository());
        ImportResult result;
        try {
            result = importTemporaryCsv(importer, inputRows);
        } catch (IOException error) {
            System.out.println("FAIL CSV — " + error.getMessage());
            return 1;
        }
        System.out.println();
        System.out.println("Data-driven · " + sample);
        int failures = checkCsvRows(inputRows, expected, result);
        printResult(result);
        return failures;
    }

    // Сравнивает результаты
    private static int checkCsvRows(List<String> rows, String[] expected, ImportResult result) {
        List<ImportError> errors = result.errors();
        int nextError = 0;
        List<String> duplicates = result.skippedDuplicates();
        int nextDuplicate = 0;
        java.util.Set<String> acceptedIds = new java.util.HashSet<>();
        int expectedAccepted = 0;
        int passed = 0;
        int failed = 0;
        for (int i = 1; i < expected.length; i++) {
            String outcome = expected[i];
            if (outcome == null) {
                continue;
            }
            int lineNumber = i + 1;
            try {
                ImportError rowError = null;
                if (nextError < errors.size() && errors.get(nextError).lineNumber() == lineNumber) {
                    rowError = errors.get(nextError);
                    nextError++;
                }

                String inn = rows.get(i).split(";", -1)[0];
                boolean matches;
                if (outcome.equals("OK")) {
                    expectedAccepted++;
                    matches = rowError == null && acceptedIds.add(inn);
                } else if (outcome.equals("SKIP")) {
                    matches = rowError == null && acceptedIds.contains(inn)
                            && nextDuplicate < duplicates.size() && duplicates.get(nextDuplicate).equals(inn);
                    nextDuplicate++;
                } else if (outcome.startsWith("ERR:")) {
                    String reason = outcome.substring(4);
                    matches = rowError != null && rowError.message().contains(reason);
                } else {
                    throw new IllegalArgumentException("неизвестное ожидание " + outcome);
                }

                if (matches) {
                    System.out.println("PASS  строка " + lineNumber + "  " + outcome);
                    passed++;
                } else {
                    String actual = "OK";
                    if (rowError != null) {
                        actual = "ERR:" + rowError.message();
                    }
                    System.out.println("FAIL  строка " + lineNumber + "  ожидали " + outcome + ", получили " + actual);
                    failed++;
                }
            } catch (Exception error) {
                System.out.println("FAIL  строка " + lineNumber + "  " + error.getMessage());
                failed++;
            }
        }
        System.out.println("CSV: " + passed + "/" + (passed + failed) + " PASS");
        if (result.accepted() != expectedAccepted || result.rejected() != nextError || nextDuplicate != duplicates.size()) {
            System.out.println("FAIL CSV — итоги импорта не совпали с колонкой expected");
            failed++;
        }
        return failed;
    }

    // Принимает ввод
    private static void runInteractive() throws IOException {
        BufferedReader console = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String path = readAnswer(console, "Путь к CSV (Enter для ручного ввода): ");
        if (path == null) {
            return;
        }

        ClientImporter importer = new ClientImporter(new ClientRepository());
        if (!path.isBlank()) {
            printResult(importer.importFile(Path.of(path)));
            return;
        }
        String inn = readAnswer(console, "ИНН: ");
        String name = readAnswer(console, "Имя: ");
        String email = readAnswer(console, "Email: ");
        if (inn != null && name != null && email != null) {
            printResult(importExamples(importer, HEADER, inn + ";" + name + ";" + email));
        }
    }

    // Читает ответ
    private static String readAnswer(BufferedReader console, String prompt) throws IOException {
        System.out.print(prompt);
        System.out.flush();
        return console.readLine();
    }

    // Печатает итоги
    private static void printResult(ImportResult result) {
        System.out.printf("accepted=%d, rejected=%d, skippedDuplicates=%d%n",
                result.accepted(), result.rejected(), result.skippedDuplicates().size());
        System.out.println("Пропущенные ИНН: " + result.skippedDuplicates());
        for (ImportError error : result.errors()) {
            System.out.println("  " + error);
        }
    }

    // Импортирует примеры
    private static ImportResult importExamples(ClientImporter importer, String... rows)
            throws IOException {
        // String... позволяет записать строки примера прямо в вызове метода.
        return importTemporaryCsv(importer, List.of(rows));
    }

    // Импортирует CSV
    private static ImportResult importTemporaryCsv(ClientImporter importer, List<String> rows)
            throws IOException {
        Path file = Files.createTempFile("pr11-", ".csv");
        try {
            Files.write(file, rows, StandardCharsets.UTF_8);
            return importer.importFile(file);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    // Проверяет сохранность
    private static boolean failedFileKeepsRepository() throws IOException {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);
        importExamples(importer, HEADER, FIRST);
        Path file = Files.createTempFile("pr11-malformed-", ".csv");
        try {
            String start = HEADER + "\n" + INN + ";Новое имя;\n" + SECOND + "\n";
            // Добавляем ошибочный байт после длинного корректного начала файла.
            Files.writeString(file, start + "# buffer\n".repeat(4_000), StandardCharsets.UTF_8);
            Files.write(file, new byte[] {(byte) 0xFF}, StandardOpenOption.APPEND);
            importer.importFile(file);
            return false;
        } catch (MalformedInputException expected) {
            Client before = new Client(INN, "Иван", "ivan@example.com");
            return before.equals(repository.findByInn(INN))
                    && repository.findByInn("123456789012") == null;
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
