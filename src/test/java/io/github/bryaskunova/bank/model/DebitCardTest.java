package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InsufficientFundsException;
import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Поведение, специфичное для дебетовой карты. Общие правила пополнения, списания и создания
 * проверяются для всех продуктов сразу в параметризованных тестах.
 */
class DebitCardTest {

    private static BigDecimal rub(String value) {
        return new BigDecimal(value);
    }

    @Test
    @DisplayName("Карта возвращает название, валюту и начальный баланс")
    void shouldReturnNameCurrencyAndInitialBalanceWhenCreated() {
        DebitCard card = new DebitCard("Дебетовая", Currency.RUB, rub("100"));

        assertEquals("Дебетовая", card.getName());
        assertEquals(Currency.RUB, card.getCurrency());
        assertEquals(rub("100.00"), card.getBalance());
    }

    @Test
    @DisplayName("Отказ в списании сообщает запрошенную сумму и доступный баланс")
    void shouldReportRequestedAndAvailableAmountsWhenInsufficientFunds() {
        DebitCard card = new DebitCard("Дебетовая", Currency.RUB, rub("100.00"));

        InsufficientFundsException exception =
                assertThrows(InsufficientFundsException.class, () -> card.withdraw(rub("100.01")));

        assertEquals(rub("100.01"), exception.getRequested());
        assertEquals(rub("100.00"), exception.getAvailable());
        assertEquals("Недостаточно средств: баланс=100.00, запрошено=100.01", exception.getMessage());
    }

    @Test
    @DisplayName("После пополнения можно списать больше прежнего баланса")
    void shouldAllowWithdrawOfToppedUpFunds() {
        DebitCard card = new DebitCard("Дебетовая", Currency.RUB, rub("10.00"));

        card.topUp(rub("90.00"));
        card.withdraw(rub("100.00"));

        assertEquals(rub("0.00"), card.getBalance());
    }
}
