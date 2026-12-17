package ru.edu.pr11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

// Проверки премий
public class SelfCheck {
    private static int passed;
    private static int failed;

    // Успешная проверка
    private static void pass(String name) {
        passed++;
        System.out.println("PASS " + name);
    }

    // Ошибка проверки
    private static void fail(String name) {
        failed++;
        System.out.println("FAIL " + name);
    }

    // Сверка результата
    private static void check(String name, boolean correct) {
        if (correct) {
            pass(name);
        } else {
            fail(name);
        }
    }

    // Расчёт премии
    private static double bonus(double salary, double kpi, int rating, int years) {
        EmployeePerformance employee = new EmployeePerformance(salary, kpi, rating, years);
        BonusCalculator calculator = new BonusCalculator();
        return calculator.calculate(employee);
    }

    // Сравнение сумм
    private static boolean sameBonus(double actual, double expected) {
        return Math.abs(actual - expected) < 0.001;
    }

    // Проверка премий
    private static void unitTests() {
        try {
            EmployeePerformance employee = new EmployeePerformance(100000, 85, 4, 2);
            boolean sameSalary = employee.salary() == 100000 && employee.kpiPercent() == 85;
            boolean sameRating = employee.rating() == 4 && employee.years() == 2;
            check("Поля сотрудника", sameSalary && sameRating);
        } catch (Exception error) {
            fail("Поля сотрудника — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 85, 4, 2);
            check("Типовой расчёт", sameBonus(actual, 15000));
        } catch (Exception error) {
            fail("Типовой расчёт — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 84.99, 4, 2);
            check("KPI 84.99", sameBonus(actual, 5000));
        } catch (Exception error) {
            fail("KPI 84.99 — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 85, 4, 2);
            check("KPI 85.00", sameBonus(actual, 15000));
        } catch (Exception error) {
            fail("KPI 85.00 — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 85, 5, 2);
            check("Рейтинг 5", sameBonus(actual, 20000));
        } catch (Exception error) {
            fail("Рейтинг 5 — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 85, 4, 6);
            check("Стаж 6", sameBonus(actual, 17000));
        } catch (Exception error) {
            fail("Стаж 6 — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 85, 5, 6);
            check("Рейтинг и стаж", sameBonus(actual, 22000));
        } catch (Exception error) {
            fail("Рейтинг и стаж — " + error.getMessage());
        }

        try {
            bonus(-1, 85, 4, 2);
            fail("Отрицательная зарплата — ошибки нет");
        } catch (IllegalArgumentException error) {
            pass("Отрицательная зарплата");
        } catch (Exception error) {
            fail("Отрицательная зарплата — " + error.getMessage());
        }

        try {
            bonus(100000, -1, 4, 2);
            fail("Отрицательный KPI — ошибки нет");
        } catch (IllegalArgumentException error) {
            pass("Отрицательный KPI");
        } catch (Exception error) {
            fail("Отрицательный KPI — " + error.getMessage());
        }

        try {
            bonus(100000, 85, 0, 2);
            fail("Рейтинг 0 — ошибки нет");
        } catch (IllegalArgumentException error) {
            pass("Рейтинг 0");
        } catch (Exception error) {
            fail("Рейтинг 0 — " + error.getMessage());
        }

        try {
            bonus(100000, 85, 6, 2);
            fail("Рейтинг 6 — ошибки нет");
        } catch (IllegalArgumentException error) {
            pass("Рейтинг 6");
        } catch (Exception error) {
            fail("Рейтинг 6 — " + error.getMessage());
        }

        try {
            bonus(100000, 85, 4, -1);
            fail("Отрицательный стаж — ошибки нет");
        } catch (IllegalArgumentException error) {
            pass("Отрицательный стаж");
        } catch (Exception error) {
            fail("Отрицательный стаж — " + error.getMessage());
        }

        try {
            double actual = bonus(0, 85, 4, 2);
            check("Нулевая зарплата", sameBonus(actual, 0));
        } catch (Exception error) {
            fail("Нулевая зарплата — " + error.getMessage());
        }

        try {
            BonusCalculator calculator = new BonusCalculator();
            EmployeePerformance first = new EmployeePerformance(100000, 100, 5, 16);
            EmployeePerformance second = new EmployeePerformance(100000, 85, 4, 2);
            calculator.calculate(first);
            double actual = calculator.calculate(second);
            check("Независимость расчётов", sameBonus(actual, 15000));
        } catch (Exception error) {
            fail("Независимость расчётов — " + error.getMessage());
        }

        try {
            double standard = bonus(100000, 70, 4, 2);
            double increased = bonus(100000, 70, 5, 2);
            check("Надбавка за рейтинг", sameBonus(increased - standard, 5000));
        } catch (Exception error) {
            fail("Надбавка за рейтинг — " + error.getMessage());
        }

        try {
            double below = bonus(1000, 84.99, 4, 0);
            double atLimit = bonus(1000, 85, 4, 0);
            check("Граница KPI", sameBonus(below, 50) && sameBonus(atLimit, 150));
        } catch (Exception error) {
            fail("Граница KPI — " + error.getMessage());
        }

        try {
            bonus(100000, 101, 4, 2);
            fail("KPI выше 100 — ошибки нет");
        } catch (IllegalArgumentException error) {
            pass("KPI выше 100");
        } catch (Exception error) {
            fail("KPI выше 100 — " + error.getMessage());
        }

        try {
            double actual = bonus(100000, 70, 5, 6);
            check("Сумма ставок на низком KPI", sameBonus(actual, 12000));
        } catch (Exception error) {
            fail("Сумма ставок на низком KPI — " + error.getMessage());
        }

        // Вариант 21
        check("Прежний порог 80", sameBonus(bonus(100000, 80, 4, 2), 5000));
        check("KPI 85.01", sameBonus(bonus(100000, 85.01, 4, 2), 15000));
        check("Стаж 16 лет", sameBonus(bonus(100000, 85, 4, 16), 17000));
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance employee = new EmployeePerformance(100000, 85, 5, 6);
        check("Лимит ниже премии", sameBonus(calculator.calculate(employee, 15000), 15000));
        check("Лимит равен премии", sameBonus(calculator.calculate(employee, 22000), 22000));
        check("Лимит выше премии", sameBonus(calculator.calculate(employee, 30000), 22000));
        check("Нулевой лимит", sameBonus(calculator.calculate(employee, 0), 0));
    }

    // Чтение файла
    private static void readCsv(Path path) throws IOException {
        int row = 0;
        for (String line : Files.readAllLines(path)) {
            row++;
            line = line.split("#", 2)[0].trim();
            if (line.isEmpty() || line.startsWith("salary;")) {
                continue;
            }
            String label = "CSV " + row;
            String[] fields = line.split(";", -1);
            if (fields.length < 4 || fields.length > 5) {
                fail(label + " — неверные поля");
                continue;
            }

            try {
                double salary = Double.parseDouble(fields[0]);
                double kpi = Double.parseDouble(fields[1]);
                int rating = Integer.parseInt(fields[2]);
                int years = Integer.parseInt(fields[3]);
                double actual = bonus(salary, kpi, rating, years);
                String result = String.format("%s — %.2f", label, actual);
                if (fields.length == 4) {
                    System.out.println(result);
                } else if (fields[4].equals("FAIL")) {
                    fail(label + " — ожидался отказ");
                } else {
                    double expected = Double.parseDouble(fields[4]);
                    check(result, sameBonus(actual, expected));
                }
            } catch (NumberFormatException error) {
                fail(label + " — неверное число");
            } catch (IllegalArgumentException error) {
                String result = label + " — " + error.getMessage();
                if (fields.length == 5) {
                    check(result, fields[4].equals("FAIL"));
                } else {
                    System.out.println(result);
                }
            }
        }
    }

    // Запуск проверок
    public static void main(String[] args) {
        unitTests();
        System.out.println("Unit: PASS=" + passed + ", FAIL=" + failed);

        Path path = Path.of("data", "sample.csv");
        if (!Files.exists(path)) {
            path = Path.of("pr14", "data", "sample.csv");
        }
        try {
            if (args.length > 0) {
                if (args[0].equals("--interactive")) {
                    System.out.print("Путь к CSV: ");
                    Scanner input = new Scanner(System.in);
                    path = Path.of(input.nextLine().trim());
                } else {
                    path = Path.of(args[0]);
                }
            }
            readCsv(path);
        } catch (Exception error) {
            fail("Чтение CSV — " + error.getMessage());
        }

        System.out.println("Итого: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
