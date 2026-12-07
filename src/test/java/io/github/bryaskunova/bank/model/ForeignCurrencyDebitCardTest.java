package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InsufficientFundsException;
import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ForeignCurrencyDebitCardTest {

    @ParameterizedTest(name = "валюта {0}")
    @EnumSource(value = Currency.class, names = "RUB", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("Карта создаётся в любой валюте, кроме RUB")
    void shouldCreateCardWhenCurrencyIsNotRub(Currency currency) {
        assertDoesNotThrow(() -> new ForeignCurrencyDebitCard("Валютная", currency, BigDecimal.TEN));
    }

    @Test
    @DisplayName("Карта в рублях - IllegalArgumentException")
    void shouldThrowIllegalArgumentExceptionWhenCurrencyIsRub() {
        assertThrows(IllegalArgumentException.class,
                () -> new ForeignCurrencyDebitCard("Валютная", Currency.RUB, BigDecimal.TEN));
    }

    @Test
    @DisplayName("Пополнение и списание работают как у дебетовой карты")
    void shouldBehaveLikeDebitCardWhenTopUpAndWithdraw() {
        ForeignCurrencyDebitCard card =
                new ForeignCurrencyDebitCard("Валютная", Currency.USD, new BigDecimal("100"));

        card.topUp(new BigDecimal("20.50"));
        card.withdraw(new BigDecimal("10.25"));

        assertEquals(new BigDecimal("110.25"), card.getBalance());
        assertEquals(Currency.USD, card.getCurrency());
    }

    @Test
    @DisplayName("Списание больше баланса - InsufficientFundsException")
    void shouldThrowInsufficientFundsExceptionWhenWithdrawMoreThanBalance() {
        ForeignCurrencyDebitCard card =
                new ForeignCurrencyDebitCard("Валютная", Currency.EUR, new BigDecimal("10"));

        assertThrows(InsufficientFundsException.class, () -> card.withdraw(new BigDecimal("10.01")));
    }

    @Test
    @DisplayName("Валютная карта является дебетовой картой")
    void shouldBeDebitCard() {
        assertInstanceOf(DebitCard.class,
                new ForeignCurrencyDebitCard("Валютная", Currency.USD, BigDecimal.ZERO));
    }
}
