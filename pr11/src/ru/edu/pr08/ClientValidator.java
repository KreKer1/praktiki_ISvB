package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

// Проверяет поля
public class ClientValidator {
    // Проверяет черновик
    public List<String> validate(ClientDraft draft) {
        List<String> errors = new ArrayList<>();
        String inn = draft.inn();
        if (!hasOnlyDigits(inn)) {
            errors.add("ИНН должен содержать только цифры");
        } else if (inn.length() != 10 && inn.length() != 12) {
            errors.add("ИНН должен содержать 10 или 12 цифр");
        }

        String name = draft.name();
        String email = draft.email();
        if (!name.equals(name.strip()) || !email.equals(email.strip())) {
            errors.add("пробелы по краям полей запрещены");
        }
        if (name.isEmpty()) {
            errors.add("имя не должно быть пустым");
        }

        // indexOf возвращает -1, если символ не найден.
        int firstAt = email.indexOf('@');
        int lastAt = email.lastIndexOf('@');
        if (firstAt == -1) {
            errors.add("email должен содержать @");
        } else if (firstAt != lastAt) {
            errors.add("email должен содержать ровно один @");
        } else {
            if (firstAt == 0) {
                errors.add("email: пустая левая часть");
            }
            if (firstAt == email.length() - 1) {
                errors.add("email: пустая правая часть");
            }
        }
        return List.copyOf(errors);
    }

    // Проверяет цифры
    private boolean hasOnlyDigits(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char symbol = text.charAt(i);
            if (symbol < '0' || symbol > '9') {
                return false;
            }
        }
        return true;
    }
}
