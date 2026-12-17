package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Проверки калькулятора
class BonusCalculatorTest {
    private final BonusCalculator calculator = new BonusCalculator();

    // Расчёт премии
    private double bonus(double salary, double kpi, int rating, int years) {
        EmployeePerformance employee = new EmployeePerformance(salary, kpi, rating, years);
        return calculator.calculate(employee);
    }

    // Граница KPI
    @ParameterizedTest
    @CsvSource({"80,5000", "84.99,5000", "85.00,15000", "85.01,15000", "100,15000"})
    void boundaryAtEightyFivePercent(double kpi, double expected) {
        double actual = bonus(100000, kpi, 4, 2);
        assertEquals(expected, actual, 0.001);
    }

    // Отрицательная зарплата
    @Test
    void negativeSalaryMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(-1, 85, 4, 2));
    }

    // Отрицательный KPI
    @Test
    void negativeKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, -1, 4, 2));
    }

    // Превышение KPI
    @Test
    void kpiAboveHundredMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, 101, 4, 2));
    }

    // Границы рейтинга
    @ParameterizedTest
    @CsvSource({"0", "6"})
    void ratingOutsideRangeMustBeRejected(int rating) {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, 85, rating, 2));
    }

    // Отрицательный стаж
    @Test
    void negativeYearsMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, 85, 4, -1));
    }

    // Нулевая зарплата
    @Test
    void zeroSalaryGivesZeroBonus() {
        double actual = bonus(0, 85, 4, 2);
        assertEquals(0, actual, 0.001);
    }

    // Надбавка рейтинга
    @ParameterizedTest
    @CsvSource({"1,15000", "4,15000", "5,20000"})
    void ratingBoundary(int rating, double expected) {
        double actual = bonus(100000, 85, rating, 2);
        assertEquals(expected, actual, 0.001);
    }

    // Границы стажа
    @ParameterizedTest
    @CsvSource({"5,15000", "6,17000", "15,17000", "16,17000"})
    void seniorityBoundary(int years, double expected) {
        double actual = bonus(100000, 85, 4, years);
        assertEquals(expected, actual, 0.001);
    }

    // Сложение надбавок
    @Test
    void rateCompositionTest() {
        double actual = bonus(100000, 85, 5, 6);
        assertEquals(22000, actual, 0.001);
    }

    // Вариант 21. Полная премия равна 22 000.
    @ParameterizedTest
    @CsvSource({"0", "15000", "22000", "30000"})
    void addMaxCapTest(double maxCap) {
        EmployeePerformance employee = new EmployeePerformance(100000, 85, 5, 6);
        double expected = maxCap < 22000 ? maxCap : 22000;
        assertEquals(expected, calculator.calculate(employee, maxCap), 0.001);
        assertEquals(22000, calculator.calculate(employee), 0.001);
    }

    @ParameterizedTest
    @CsvSource({"-1", "NaN", "Infinity"})
    void rejectsInvalidCap(double maxCap) {
        EmployeePerformance e = new EmployeePerformance(100000, 85, 5, 6);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(e, maxCap));
    }

    // Влияние стажа
    @Test
    void compareFiveAndSixYears() {
        EmployeePerformance five = new EmployeePerformance(100000, 85, 4, 5);
        EmployeePerformance six = new EmployeePerformance(100000, 85, 4, 6);
        BonusCalculator calculator = new BonusCalculator();
        double first = calculator.calculate(five);
        double second = calculator.calculate(six);
        assertEquals(15000, first, 0.01);
        assertEquals(17000, second, 0.01);
        assertEquals(2000, second - first, 0.01);
    }
}
