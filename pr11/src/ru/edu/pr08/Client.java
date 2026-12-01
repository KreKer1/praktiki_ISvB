package ru.edu.pr08;

// Готовая карточка. Record сам создаёт методы inn(), name() и email().
public record Client(String inn, String name, String email) {}
