package ru.edu.pr08;

// Поля из CSV до проверки. Например, email здесь ещё может быть пустым.
public record ClientDraft(String inn, String name, String email) {}
