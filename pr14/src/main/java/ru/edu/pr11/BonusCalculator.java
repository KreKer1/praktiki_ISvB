package ru.edu.pr11;

public class BonusCalculator {
    public double calculate(EmployeePerformance employee) {
        if (!Double.isFinite(employee.salary()) || employee.salary() < 0) {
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
        if (kpi >= 80) {
            rate = 0.15;
        }
        if (employee.rating() == 5) {
            rate += 0.05;
        }
        if (employee.years() > 5) {
            rate += 0.02;
        }
        if (employee.years() > 15) {
            rate += 0.03;
        }
        return employee.salary() * rate;
    }
}
