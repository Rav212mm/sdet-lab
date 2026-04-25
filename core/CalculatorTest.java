package com.sdetlab.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CalculatorTest {

    private final Calculator calculator = new Calculator();

    @Test
    @DisplayName("Dodawanie dwóch liczb")
    void shouldAddTwoNumbers() {
        // Given
        double a = 5.0;
        double b = 3.0;

        // When
        OperationResult result = calculator.add(a, b);

        // Then
        switch (result) {
            case Calculator.Success s -> assertThat(s.result()).isEqualTo(8.0);
            case Calculator.Error e -> throw new AssertionError("Oczekiwano sukcesu, ale otrzymano błąd: " + e.reason());
        }
    }

    @Test
    @DisplayName("Dzielenie przez zero zwraca błąd")
    void shouldReturnErrorOnDivideByZero() {
        // When
        OperationResult result = calculator.div(10.0, 0.0);

        // Then
        switch (result) {
            case Calculator.Error e -> assertThat(e.reason()).isEqualTo("Dzielenie przez zero");
            case Calculator.Success s -> throw new AssertionError("Oczekiwano błędu, ale otrzymano sukces z wynikiem: " + s.result());
        }
    }

    @ParameterizedTest(name = "{0} * {1} = {2}")
    @CsvSource({
            "2, 3, 6",
            "0, 5, 0",
            "-2, 3, -6",
            "10, 0.5, 5"
    })
    @DisplayName("Mnożenie - testy parametryzowane")
    void shouldMultiply(double a, double b, double expected) {
        // When
        OperationResult result = calculator.mul(a, b);

        // Then
        switch (result) {
            case Calculator.Success s -> assertThat(s.result()).isEqualTo(expected);
            case Calculator.Error e -> throw new AssertionError("Oczekiwano sukcesu, ale otrzymano błąd: " + e.reason());
        }
    }

    @TestFactory
    @DisplayName("Dynamic Tests: Sprawdzanie wielu operacji dodawania")
    Stream<DynamicTest> dynamicAdditionTests() {
        // Definiujemy zestaw danych: [liczba1, liczba2, oczekiwanyWynik]
        var testData = Stream.of(
            new Object[] { 10.0, 5.0, 15.0 },
            new Object[] { 20.0, 30.0, 50.0 },
            new Object[] { -5.0, 5.0, 0.0 },
            new Object[] { 0.0, 0.0, 0.0 }
        );

        return testData.map(data -> {
            double a = (double) data[0];
            double b = (double) data[1];
            double expected = (double) data[2];
            String testName = String.format("Dodawanie %.1f + %.1f powinno dać %.1f", a, b, expected);

            return DynamicTest.dynamicTest(testName, () -> {
                OperationResult result = calculator.add(a, b);
                switch (result) {
                    case Calculator.Success s -> assertThat(s.result()).isEqualTo(expected);
                    case Calculator.Error e -> throw new AssertionError("Oczekiwano sukcesu, ale otrzymano błąd: " + e.reason());
                }
            });
        });
    }
}
