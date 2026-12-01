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

public class SelfCheck {
    private static final String HEADER = "inn;name;email";
    private static final String INN = "1234567890";
    private static final String FIRST = INN + ";Иван;ivan@example.com";
    private static final String SECOND = "123456789012;Анна;anna@example.com";
    private static final String THIRD = "9876543210;Пётр;petr@example.com";
    private int passed = 0;

    public static void main(String[] args) throws IOException {
        SelfCheck selfCheck = new SelfCheck();
        if (args.length == 0) {
            selfCheck.runUnitChecks();
            runDataDriven(Path.of("data", "sample.csv"));
        } else if (args.length == 1 && args[0].equals("--interactive")) {
            runInteractive();
        } else if (args.length == 2 && args[0].equals("--data")) {
            runDataDriven(Path.of(args[1]));
        } else if (args.length == 2 && args[0].equals("--import")) {
            ClientImporter importer = new ClientImporter(new ClientRepository());
            printResult(importer.importFile(Path.of(args[1])));
        } else {
            throw new IllegalArgumentException(
                    "Запуск без аргументов, --data <путь>, --import <путь> или --interactive");
        }
    }

    private void runUnitChecks() throws IOException {
        System.out.println("SelfCheck · ПР11 · вариант 18");
        checkParser();
        checkValidator();
        checkImporter();
        checkResult();
        checkVariant();
        check("повторный импорт объединяет карточку из репозитория", updatesExistingClient());
        check("сбой UTF-8 не сохраняет часть файла в репозиторий", failedFileKeepsRepository());
        System.out.println("Unit: " + passed + "/" + passed + " PASS");
    }

    private void checkParser() {
        ClientCsvParser parser = new ClientCsvParser();
        ClientDraft expected = new ClientDraft(INN, "Иван", "ivan@example.com");
        check("парсер разбирает три поля", expected.equals(parser.parse(FIRST, 1)));

        boolean rejected = false;
        try {
            parser.parse("123;Имя", 2);
        } catch (IllegalArgumentException error) {
            rejected = error.getMessage().equals("строка 2: ожидается 3 поля, получено 2");
        }
        check("парсер отклоняет два поля", rejected);
        check("парсер пропускает пустую строку", parser.parse("", 3) == null);
    }

    private void checkValidator() {
        ClientValidator validator = new ClientValidator();
        check("ИНН из 10 цифр допустим",
                validator.validate(new ClientDraft(INN, "Иван", "a@b")).isEmpty());
        check("ИНН из 12 цифр допустим",
                validator.validate(new ClientDraft("123456789012", "Иван", "a@b")).isEmpty());
        check("ИНН из 11 цифр отклонён",
                validator.validate(new ClientDraft("12345678901", "Иван", "a@b"))
                        .contains("ИНН должен содержать 10 или 12 цифр"));
        check("буквы в ИНН отклонены",
                validator.validate(new ClientDraft("12345abc90", "Иван", "a@b"))
                        .contains("ИНН должен содержать только цифры"));
        check("email с одним @ допустим",
                validator.validate(new ClientDraft(INN, "Иван", "ivan@example.com")).isEmpty());
        check("email без @ отклонён",
                validator.validate(new ClientDraft(INN, "Иван", "ab"))
                        .contains("email должен содержать @"));
        check("email без левой части отклонён",
                validator.validate(new ClientDraft(INN, "Иван", "@b"))
                        .contains("email: пустая левая часть"));
    }

    private void checkImporter() throws IOException {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);
        ImportResult good = importExamples(importer, HEADER, FIRST, SECOND, THIRD);
        check("три корректные строки приняты", good.accepted() == 3 && good.rejected() == 0);

        ImportResult mixed = importExamples(importer, HEADER, "bad", "123;Имя;a@b", SECOND);
        check("две ошибки записаны, следующая строка принята",
                mixed.accepted() == 1 && mixed.rejected() == 2
                        && mixed.errors().get(0).lineNumber() == 2
                        && mixed.errors().get(1).lineNumber() == 3);
        check("отсутствующий файл даёт IOException", missingFileRejected(importer));
        ImportResult header = importExamples(importer, HEADER, FIRST, SECOND);
        check("заголовок пропущен", header.accepted() == 2 && header.rejected() == 0);

        ImportResult duplicate = importExamples(importer, HEADER, FIRST,
                INN + ";Новое имя;new@example.com");
        Client updated = new Client(INN, "Новое имя", "new@example.com");
        check("дубликат обновляет карточку",
                duplicate.accepted() == 2 && duplicate.rejected() == 0
                        && updated.equals(repository.findByInn(INN)));
        ImportResult skipped = importExamples(importer, HEADER, "", "  ", "# комментарий", FIRST);
        check("пустые строки и комментарии пропущены",
                skipped.accepted() == 1 && skipped.rejected() == 0);
    }

    private void checkResult() throws IOException {
        ImportResult result = new ImportResult();
        for (int i = 0; i < 5; i++) {
            result.addAccepted();
        }
        result.addError(new ImportError(6, "ошибка"));
        result.addError(new ImportError(7, "ошибка"));
        check("результат считает принятые и отклонённые строки",
                result.accepted() == 5 && result.rejected() == 2);

        ClientImporter importer = new ClientImporter(new ClientRepository());
        ImportResult malformed = importExamples(importer, HEADER, "bad");
        ImportError error = malformed.errors().get(0);
        check("сообщение содержит номер строки и причину",
                error.toString().equals("строка 2: ожидается 3 поля, получено 1"));
    }

    private void checkVariant() throws IOException {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);
        ImportResult newClient = importExamples(importer, HEADER, FIRST);
        importExamples(importer, HEADER, INN + ";Новое имя;");
        Client nameChanged = new Client(INN, "Новое имя", "ivan@example.com");
        check("18А: новое имя не стирает прежний email", nameChanged.equals(repository.findByInn(INN)));

        importExamples(importer, HEADER, INN + ";;new@example.com");
        Client bothChanged = new Client(INN, "Новое имя", "new@example.com");
        check("18А: новый email не стирает прежнее имя", bothChanged.equals(repository.findByInn(INN)));
        check("18Б: у новых карточек ноль объединённых полей", importer.addMergedFields(newClient) == 0);

        ImportResult severalUpdates = importExamples(importer, HEADER,
                INN + ";Другое имя;", INN + ";Новое имя;new@example.com");
        check("18Б: число объединённых полей суммируется",
                importer.addMergedFields(severalUpdates) == 3);
        ImportResult invalid = importExamples(importer, HEADER, INN + ";Ошибка;неверно", SECOND);
        check("18А: неверное обновление сохраняет прежнюю карточку",
                invalid.accepted() == 1 && invalid.rejected() == 1
                        && bothChanged.equals(repository.findByInn(INN))
                        && importer.addMergedFields(invalid) == 0);
        ImportResult empty = importExamples(importer, HEADER, INN + ";;");
        check("18Б: пустое обновление сохраняет карточку и даёт ноль полей",
                empty.accepted() == 1 && empty.rejected() == 0
                        && bothChanged.equals(repository.findByInn(INN))
                        && importer.addMergedFields(empty) == 0);
    }

    private static void runDataDriven(Path sample) throws IOException {
        List<String> rows = Files.readAllLines(sample, StandardCharsets.UTF_8);
        if (rows.isEmpty() || !rows.get(0).equals(HEADER + ";expected")) {
            throw new AssertionError("Ожидается заголовок inn;name;email;expected");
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
                throw new AssertionError("Нет колонки expected в строке " + (i + 1));
            }
            inputRows.add(row.substring(0, cut));
            expected[i] = row.substring(cut + 1);
        }

        ClientImporter importer = new ClientImporter(new ClientRepository());
        ImportResult result = importTemporaryCsv(importer, inputRows);
        System.out.println();
        System.out.println("Data-driven · " + sample);
        checkCsvRows(expected, result);
        printResult(result);
    }

    private static void checkCsvRows(String[] expected, ImportResult result) {
        List<ImportError> errors = result.errors();
        int nextError = 0;
        int expectedAccepted = 0;
        int checked = 0;
        for (int i = 1; i < expected.length; i++) {
            String outcome = expected[i];
            if (outcome == null) {
                continue;
            }
            int lineNumber = i + 1;
            boolean hasError = nextError < errors.size()
                    && errors.get(nextError).lineNumber() == lineNumber;
            if (outcome.equals("OK")) {
                if (hasError) {
                    throw new AssertionError("Строка " + lineNumber + " должна быть принята");
                }
                expectedAccepted++;
            } else if (outcome.startsWith("ERR:")) {
                String reason = outcome.substring(4);
                if (!hasError || !errors.get(nextError).message().contains(reason)) {
                    throw new AssertionError("Строка " + lineNumber + ". Ожидалась ошибка: " + reason);
                }
                nextError++;
            } else {
                throw new AssertionError("Неизвестный expected в строке " + lineNumber);
            }
            System.out.printf("PASS  строка %d  %s%n", lineNumber, outcome);
            checked++;
        }
        if (result.accepted() != expectedAccepted || result.rejected() != nextError) {
            throw new AssertionError("Итоги импорта не совпали с колонкой expected");
        }
        System.out.println("CSV: " + checked + "/" + checked + " PASS");
    }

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

    private static String readAnswer(BufferedReader console, String prompt) throws IOException {
        System.out.print(prompt);
        System.out.flush();
        return console.readLine();
    }

    private static void printResult(ImportResult result) {
        System.out.printf("accepted=%d, rejected=%d, mergedFields=%d%n",
                result.accepted(), result.rejected(), result.mergedFields());
        for (ImportError error : result.errors()) {
            System.out.println("  " + error);
        }
    }

    // String... позволяет записать строки примера прямо в вызове метода.
    private static ImportResult importExamples(ClientImporter importer, String... rows)
            throws IOException {
        return importTemporaryCsv(importer, List.of(rows));
    }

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

    private static boolean missingFileRejected(ClientImporter importer) throws IOException {
        Path folder = Files.createTempDirectory("pr11-missing-");
        try {
            importer.importFile(folder.resolve("missing.csv"));
            return false;
        } catch (IOException expected) {
            return true;
        } finally {
            Files.delete(folder);
        }
    }

    private static boolean updatesExistingClient() throws IOException {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(repository);
        ImportResult first = importExamples(importer, HEADER, FIRST);
        ImportResult second = importExamples(importer, HEADER, INN + ";;new@example.com");
        Client updated = new Client(INN, "Иван", "new@example.com");
        return importer.addMergedFields(first) == 0 && importer.addMergedFields(second) == 1
                && updated.equals(repository.findByInn(INN));
    }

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

    private void check(String name, boolean correct) {
        if (!correct) {
            throw new AssertionError(name);
        }
        passed++;
        System.out.printf("PASS %02d  %s%n", passed, name);
    }
}
