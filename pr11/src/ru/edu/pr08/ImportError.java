package ru.edu.pr08;

// Описывает ошибку
public record ImportError(int lineNumber, String message) {
    // Форматирует ошибку
    @Override
    public String toString() {
        // Печатаем номер и причину вместе. Внутри объекта они хранятся отдельно.
        return "строка " + lineNumber + ": " + message;
    }
}
