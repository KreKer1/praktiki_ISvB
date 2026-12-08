package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BonusCalculatorTest {
    private final BonusCalculator calculator = new BonusCalculator();

    private double bonus(double salary, double kpi, int rating, int years) {
        return calculator.calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    @ParameterizedTest
    @CsvSource({"79.99,5000", "80.00,15000", "80.01,15000"})
    void boundaryAtEightyPercent(double kpi, double expected) {
        assertEquals(expected, bonus(100000, kpi, 4, 2), 0.001);
    }

    @Test
    void negativeSalaryMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(-1, 80, 4, 2));
    }

    @Test
    void negativeKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, -1, 4, 2));
    }

    @Test
    void kpiAboveHundredMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, 101, 4, 2));
    }

    @ParameterizedTest
    @CsvSource({"0", "6"})
    void ratingOutsideRangeMustBeRejected(int rating) {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, 80, rating, 2));
    }

    @Test
    void negativeYearsMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(100000, 80, 4, -1));
    }

    @Test
    void zeroSalaryGivesZeroBonus() {
        assertEquals(0, bonus(0, 80, 4, 2), 0.001);
    }

    @ParameterizedTest
    @CsvSource({"1,15000", "4,15000", "5,20000"})
    void ratingBoundary(int rating, double expected) {
        assertEquals(expected, bonus(100000, 80, rating, 2), 0.001);
    }

    @ParameterizedTest
    @CsvSource({"5,15000", "6,17000", "15,17000", "16,20000"})
    void seniorityBoundary(int years, double expected) {
        assertEquals(expected, bonus(100000, 80, 4, years), 0.001);
    }

    @Test
    void rateCompositionTest() {
        assertEquals(22000, bonus(100000, 80, 5, 6), 0.001);
    }

    @Test
    void addFullBonusTest() {
        assertEquals(25000, bonus(100000, 80, 5, 16), 0.001);
    }
}
