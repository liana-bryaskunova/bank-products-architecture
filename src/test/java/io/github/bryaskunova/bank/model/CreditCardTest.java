package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreditCardTest {

    private static BigDecimal rub(String value) {
        return new BigDecimal(value);
    }

    private static CreditCard cardWith(String balance) {
        return new CreditCard("Кредитная", Currency.RUB, rub(balance), rub("24.9"));
    }

    @Test
    @DisplayName("Карта возвращает название, валюту, баланс и процентную ставку")
    void shouldReturnCreatedParameters() {
        CreditCard card = cardWith("100");

        assertEquals("Кредитная", card.getName());
        assertEquals(Currency.RUB, card.getCurrency());
        assertEquals(rub("100.00"), card.getBalance());
        assertEquals(rub("24.9"), card.getInterestRate());
    }

    @ParameterizedTest(name = "баланс {0}")
    @ValueSource(strings = {"0", "0.01", "500.00"})
    @DisplayName("Задолженность равна нулю, пока баланс неотрицателен")
    void shouldReturnZeroDebtWhenBalanceIsNotNegative(String balance) {
        assertEquals(rub("0.00"), cardWith(balance).getDebt());
    }

    @ParameterizedTest(name = "баланс {0}, списание {1}, долг {2}")
    @CsvSource({
            "100.00, 350.50, 250.50",
            "0,      300.00, 300.00",
            "0,      0.01,   0.01",
            "100.00, 100.00, 0.00",
            "100.00, 99.99,  0.00"
    })
    @DisplayName("Задолженность равна max(0, -баланс) после списания")
    void shouldCalculateDebtAfterWithdraw(String balance, String withdrawal, String expectedDebt) {
        CreditCard card = cardWith(balance);

        card.withdraw(rub(withdrawal));

        assertEquals(rub(expectedDebt), card.getDebt());
    }

    @ParameterizedTest(name = "долг после списания {1}, пополнение {2}: долг {3}, баланс {4}")
    @CsvSource({
            "0, 300.00, 100.00, 200.00, -200.00",
            "0, 100.00, 100.00, 0.00,   0.00",
            "0, 100.00, 130.00, 0.00,   30.00",
            "0, 0.01,   0.01,   0.00,   0.00"
    })
    @DisplayName("Пополнение уменьшает задолженность, а излишек увеличивает баланс")
    void shouldDecreaseDebtWhenTopUp(String balance, String withdrawal, String topUp,
                                     String expectedDebt, String expectedBalance) {
        CreditCard card = cardWith(balance);
        card.withdraw(rub(withdrawal));

        card.topUp(rub(topUp));

        assertEquals(rub(expectedDebt), card.getDebt());
        assertEquals(rub(expectedBalance), card.getBalance());
    }

    @Test
    @DisplayName("Лимита нет: можно уйти в минус на любую сумму")
    void shouldAllowWithdrawOfAnyAmountWhenNoCreditLimit() {
        CreditCard card = cardWith("0");

        assertDoesNotThrow(() -> card.withdraw(rub("1000000000.00")));

        assertEquals(rub("1000000000.00"), card.getDebt());
    }

    @ParameterizedTest(name = "ставка {0}")
    @ValueSource(strings = {"-0.01", "-0.1", "-100"})
    @DisplayName("Отрицательная ставка - IllegalArgumentException")
    void shouldThrowIllegalArgumentExceptionWhenInterestRateIsNegative(String rate) {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditCard("Кредитная", Currency.RUB, rub("0"), rub(rate)));
    }

    @Test
    @DisplayName("Отсутствующая ставка - IllegalArgumentException")
    void shouldThrowIllegalArgumentExceptionWhenInterestRateIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditCard("Кредитная", Currency.RUB, rub("0"), null));
    }

    @ParameterizedTest(name = "ставка {0}")
    @ValueSource(strings = {"0", "0.00", "24.9", "100"})
    @DisplayName("Неотрицательная ставка допустима, включая нулевую")
    void shouldAcceptNonNegativeInterestRate(String rate) {
        CreditCard card = new CreditCard("Кредитная", Currency.RUB, rub("0"), rub(rate));

        assertEquals(rub(rate), card.getInterestRate());
    }
}
