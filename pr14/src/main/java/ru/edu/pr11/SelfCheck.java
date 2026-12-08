package ru.edu.pr11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class SelfCheck {
    private static int passed;
    private static int failed;

    private static void check(String name, boolean correct) {
        if (correct) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static double bonus(double salary, double kpi, int rating, int years) {
        EmployeePerformance employee = new EmployeePerformance(salary, kpi, rating, years);
        return new BonusCalculator().calculate(employee);
    }

    private static boolean equal(double actual, double expected) {
        return Math.abs(actual - expected) < 0.001;
    }

    private static boolean rejected(double salary, double kpi, int rating, int years) {
        try {
            bonus(salary, kpi, rating, years);
            return false;
        } catch (IllegalArgumentException error) {
            return true;
        }
    }

    private static void unitTests() {
        EmployeePerformance employee = new EmployeePerformance(100000, 80, 4, 2);
        check("Поля сотрудника", employee.salary() == 100000 && employee.kpiPercent() == 80
                && employee.rating() == 4 && employee.years() == 2);
        check("Типовой расчёт", equal(new BonusCalculator().calculate(employee), 15000));
        check("KPI 79.99", equal(bonus(100000, 79.99, 4, 2), 5000));
        check("KPI 80.00", equal(bonus(100000, 80, 4, 2), 15000));
        check("Рейтинг 5", equal(bonus(100000, 80, 5, 2), 20000));
        check("Стаж 6", equal(bonus(100000, 80, 4, 6), 17000));
        check("Рейтинг и стаж", equal(bonus(100000, 80, 5, 6), 22000));
        check("Отрицательная зарплата", rejected(-1, 80, 4, 2));
        check("Отрицательный KPI", rejected(100000, -1, 4, 2));
        check("Рейтинг 0", rejected(100000, 80, 0, 2));
        check("Рейтинг 6", rejected(100000, 80, 6, 2));
        check("Отрицательный стаж", rejected(100000, 80, 4, -1));
        check("Нулевая зарплата", equal(bonus(0, 80, 4, 2), 0));

        BonusCalculator calculator = new BonusCalculator();
        calculator.calculate(new EmployeePerformance(100000, 100, 5, 16));
        check("Независимость расчётов", equal(calculator.calculate(employee), 15000));
        check("Одна надбавка за рейтинг", equal(bonus(100000, 70, 5, 2) - bonus(100000, 70, 4, 2), 5000));
        check("Две стороны порога KPI", equal(bonus(1000, 79.99, 4, 0), 50)
                && equal(bonus(1000, 80, 4, 0), 150));
        check("Исключение при KPI выше 100", rejected(100000, 101, 4, 2));
        check("Сумма ставок на низком KPI", equal(bonus(100000, 70, 5, 6), 12000));

        check("Стаж 15", equal(bonus(100000, 80, 4, 15), 17000));
        check("Стаж 16", equal(bonus(100000, 80, 4, 16), 20000));
        check("Полный набор надбавок", equal(bonus(100000, 80, 5, 16), 25000));
        check("Полный набор при другой зарплате", equal(bonus(60000, 80, 5, 16), 15000));
    }

    private static void readCsv(Path path) throws IOException {
        int lineNumber = 0;
        for (String line : Files.readAllLines(path)) {
            lineNumber++;
            line = line.split("#", 2)[0].trim();
            if (line.isEmpty() || line.startsWith("salary;")) {
                continue;
            }
            String[] fields = line.split(";", -1);
            if (fields.length < 4 || fields.length > 5) {
                check("CSV " + lineNumber + " — неверные поля", false);
                continue;
            }
            try {
                double salary = Double.parseDouble(fields[0]);
                double kpi = Double.parseDouble(fields[1]);
                int rating = Integer.parseInt(fields[2]);
                int years = Integer.parseInt(fields[3]);
                double actual = bonus(salary, kpi, rating, years);
                if (fields.length == 4) {
                    System.out.printf("CSV %d — %.2f%n", lineNumber, actual);
                } else {
                    boolean correct = !fields[4].equals("FAIL") && equal(actual, Double.parseDouble(fields[4]));
                    check(String.format("CSV %d — %.2f", lineNumber, actual), correct);
                }
            } catch (NumberFormatException error) {
                check("CSV " + lineNumber + " — неверное число", false);
            } catch (IllegalArgumentException error) {
                if (fields.length == 5) {
                    check("CSV " + lineNumber + " — " + error.getMessage(), fields[4].equals("FAIL"));
                } else {
                    System.out.println("CSV " + lineNumber + " — " + error.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        unitTests();
        System.out.println("Unit: PASS=" + passed + ", FAIL=" + failed);
        String filename = "data/sample.csv";
        if (args.length > 0 && args[0].equals("--interactive")) {
            System.out.print("Путь к CSV: ");
            Scanner input = new Scanner(System.in);
            if (!input.hasNextLine()) {
                System.out.println("Путь не введён");
                System.exit(1);
            }
            filename = input.nextLine().trim();
        } else if (args.length > 0) {
            filename = args[0];
        }
        try {
            readCsv(Path.of(filename));
        } catch (IOException | IllegalArgumentException error) {
            check("Чтение файла " + filename + " (" + error.getMessage() + ")", false);
        }
        System.out.println("Итого: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
