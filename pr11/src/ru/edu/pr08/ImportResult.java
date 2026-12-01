package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ImportResult {
    private int accepted;
    private int mergedFields;
    private final List<ImportError> errors = new ArrayList<>();

    public void addAccepted() {
        accepted++;
    }

    public void addError(ImportError error) {
        errors.add(error);
    }

    public int accepted() {
        return accepted;
    }

    public int rejected() {
        // На одну отклонённую строку создаётся один ImportError.
        return errors.size();
    }

    public List<ImportError> errors() {
        // Возвращаем копию, чтобы вызывающий код не менял список ошибок.
        return List.copyOf(errors);
    }

    void recordMergedFields(int count) {
        mergedFields += count;
    }

    int mergedFields() {
        return mergedFields;
    }
}
