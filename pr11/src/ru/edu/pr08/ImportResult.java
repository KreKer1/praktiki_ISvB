package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

// Хранит итоги
public class ImportResult {
    private int accepted;
    private final List<String> skippedDuplicates = new ArrayList<>();
    private final List<ImportError> errors = new ArrayList<>();

    // Считает принятые
    public void addAccepted() {
        accepted++;
    }

    // Записывает ошибку
    public void addError(ImportError error) {
        errors.add(error);
    }

    // Возвращает принятые
    public int accepted() {
        return accepted;
    }

    // Считает отклонённые
    public int rejected() {
        // На одну отклонённую строку создаётся один ImportError.
        return errors.size();
    }

    // Копирует ошибки
    public List<ImportError> errors() {
        // Возвращаем копию, чтобы вызывающий код не менял список ошибок.
        return List.copyOf(errors);
    }

    void skipDuplicate(String inn) {
        skippedDuplicates.add(inn);
    }

    public List<String> skippedDuplicates() {
        return List.copyOf(skippedDuplicates);
    }
}
