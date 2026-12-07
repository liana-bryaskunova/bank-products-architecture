package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.ProductClosedException;
import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Жизненный цикл вклада. Общие правила пополнения и создания проверяются
 * для всех продуктов сразу в параметризованных тестах.
 */
class DepositTest {

    private static BigDecimal rub(String value) {
        return new BigDecimal(value);
    }

    private static Deposit depositWith(String balance) {
        return new Deposit("Накопительный", Currency.RUB, rub(balance));
    }

    @Test
    @DisplayName("Вклад возвращает название, валюту и баланс и создаётся открытым")
    void shouldReturnCreatedParametersAndBeOpen() {
        Deposit deposit = depositWith("1000");

        assertEquals("Накопительный", deposit.getName());
        assertEquals(Currency.RUB, deposit.getCurrency());
        assertEquals(rub("1000.00"), deposit.getBalance());
        assertFalse(deposit.isClosed());
    }

    @ParameterizedTest(name = "баланс {0}, пополнение {1}, выплата {2}")
    @CsvSource({
            "1000.00, 500.50, 1500.50",
            "0,       0.01,   0.01",
            "0.01,    0.01,   0.02",
            "100.00,  1E+2,   200.00"
    })
    @DisplayName("Закрытие возвращает сумму к выплате и обнуляет баланс")
    void shouldReturnPayoutAndZeroBalanceWhenClose(String balance, String topUp, String expectedPayout) {
        Deposit deposit = depositWith(balance);
        deposit.topUp(rub(topUp));

        BigDecimal payout = deposit.close();

        assertEquals(rub(expectedPayout), payout);
        assertEquals(rub("0.00"), deposit.getBalance());
        assertTrue(deposit.isClosed());
    }

    @ParameterizedTest(name = "баланс {0}")
    @ValueSource(strings = {"0", "0.00"})
    @DisplayName("Закрытие пустого вклада возвращает ноль")
    void shouldReturnZeroPayoutWhenCloseEmptyDeposit(String balance) {
        Deposit deposit = depositWith(balance);

        assertEquals(rub("0.00"), deposit.close());
        assertTrue(deposit.isClosed());
    }

    @ParameterizedTest(name = "пополнение {0}")
    @ValueSource(strings = {"0.01", "10", "1000.50"})
    @DisplayName("Пополнение закрытого вклада - ProductClosedException, баланс остаётся нулевым")
    void shouldThrowProductClosedExceptionWhenTopUpClosedDeposit(String amount) {
        Deposit deposit = depositWith("1000.00");
        deposit.close();

        assertThrows(ProductClosedException.class, () -> deposit.topUp(rub(amount)));

        assertEquals(rub("0.00"), deposit.getBalance());
    }

    @Test
    @DisplayName("Повторное закрытие - ProductClosedException")
    void shouldThrowProductClosedExceptionWhenCloseTwice() {
        Deposit deposit = depositWith("1000.00");
        deposit.close();

        assertThrows(ProductClosedException.class, deposit::close);
    }

    @Test
    @DisplayName("Закрытый вклад по-прежнему отдаёт баланс без исключения")
    void shouldReturnBalanceWhenDepositIsClosed() {
        Deposit deposit = depositWith("10.00");
        deposit.close();

        assertEquals(rub("0.00"), deposit.getBalance());
    }

    @Test
    @DisplayName("Вклад не поддерживает списание")
    void shouldNotSupportWithdrawal() {
        Object deposit = depositWith("10.00");

        assertFalse(deposit instanceof Withdrawable);
    }
}
