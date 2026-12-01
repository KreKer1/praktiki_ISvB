package ru.edu.pr08;

public record ImportError(int lineNumber, String message) {
    // Печатаем номер и причину вместе. Внутри объекта они хранятся отдельно.
    @Override
    public String toString() {
        return "строка " + lineNumber + ": " + message;
    }
}
