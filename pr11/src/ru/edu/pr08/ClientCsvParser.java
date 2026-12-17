package ru.edu.pr08;

// Разбирает CSV
public class ClientCsvParser {
    // Уточняет ошибку
    public ClientDraft parse(String line, int lineNumber) {
        try {
            return parse(line);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("строка " + lineNumber + ": " + error.getMessage());
        }
    }

    // Разбирает строку
    ClientDraft parse(String line) {
        // В импорте номер строки хранится отдельно, в ImportError.
        if (line.isBlank() || line.startsWith("#")) {
            return null;
        }

        // Сохраняем пустое последнее поле для проверки email.
        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("ожидается 3 поля, получено " + fields.length);
        }
        return new ClientDraft(fields[0], fields[1], fields[2]);
    }
}
