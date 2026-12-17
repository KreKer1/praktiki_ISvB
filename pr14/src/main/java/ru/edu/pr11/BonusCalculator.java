package ru.edu.pr11;

// Премии сотрудников
public class BonusCalculator {
    // Расчёт премии
    public double calculate(EmployeePerformance employee) {
        double salary = employee.salary();
        if (salary < 0 || !Double.isFinite(salary)) {
            throw new IllegalArgumentException("Зарплата должна быть неотрицательным числом");
        }
        double kpi = employee.kpiPercent();
        if (!Double.isFinite(kpi) || kpi < 0 || kpi > 100) {
            throw new IllegalArgumentException("KPI должен быть от 0 до 100");
        }
        if (employee.rating() < 1 || employee.rating() > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }
        if (employee.years() < 0) {
            throw new IllegalArgumentException("Стаж не может быть отрицательным");
        }

        double rate = 0.05;
        if (kpi >= 85) {
            rate = 0.15;
        }
        if (employee.rating() == 5) {
            rate += 0.05;
        }
        if (employee.years() > 5) {
            rate += 0.02;
        }
        return salary * rate;
    }

    // Ограничение применяется только при явной передаче лимита.
    public double calculate(EmployeePerformance employee, double maxCap) {
        if (!Double.isFinite(maxCap) || maxCap < 0) {
            throw new IllegalArgumentException("Лимит должен быть конечным и неотрицательным");
        }
        return Math.min(calculate(employee), maxCap);
    }
}
