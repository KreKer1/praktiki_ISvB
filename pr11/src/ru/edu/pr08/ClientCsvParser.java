package ru.edu.pr08;

public class ClientCsvParser {
    public ClientDraft parse(String line, int lineNumber) {
        try {
            return parse(line);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("строка " + lineNumber + ": " + error.getMessage());
        }
    }

    // В импорте номер строки хранится отдельно, в ImportError.
    ClientDraft parse(String line) {
        if (line.isBlank() || line.startsWith("#")) {
            return null;
        }

        // -1 сохраняет пустые поля в конце. Так можно обновить только имя.
        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("ожидается 3 поля, получено " + fields.length);
        }
        return new ClientDraft(fields[0], fields[1], fields[2]);
    }
}
