package io.github.bryaskunova.bank.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrencyTest {

    @Test
    @DisplayName("Набор валют содержит RUB, USD и EUR")
    void shouldContainRubUsdAndEur() {
        assertEquals(3, Currency.values().length);
        assertEquals(Currency.RUB, Currency.valueOf("RUB"));
        assertEquals(Currency.USD, Currency.valueOf("USD"));
        assertEquals(Currency.EUR, Currency.valueOf("EUR"));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Currency.class)
    @DisplayName("У каждой валюты задано неотрицательное количество знаков после запятой")
    void shouldHaveNonNegativeFractionDigits(Currency currency) {
        assertTrue(currency.getFractionDigits() >= 0);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Currency.class)
    @DisplayName("Для RUB, USD и EUR - два знака после запятой")
    void shouldHaveTwoFractionDigitsForCurrentCurrencies(Currency currency) {
        assertEquals(2, currency.getFractionDigits());
    }
}
