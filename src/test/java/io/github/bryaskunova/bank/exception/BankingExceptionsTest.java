package io.github.bryaskunova.bank.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankingExceptionsTest {

    @Test
    @DisplayName("InsufficientFundsException хранит суммы и формирует понятное сообщение")
    void shouldExposeAmountsAndMessageWhenInsufficientFunds() {
        var exception = new InsufficientFundsException(new BigDecimal("150.00"), new BigDecimal("100.00"));

        assertEquals(new BigDecimal("150.00"), exception.getRequested());
        assertEquals(new BigDecimal("100.00"), exception.getAvailable());
        assertEquals("Недостаточно средств: баланс=100.00, запрошено=150.00", exception.getMessage());
    }

    @Test
    @DisplayName("ProductClosedException называет закрытый продукт в сообщении")
    void shouldMentionProductNameWhenProductClosed() {
        var exception = new ProductClosedException("Вклад Накопительный");

        assertTrue(exception.getMessage().contains("Вклад Накопительный"));
    }

    @Test
    @DisplayName("Все доменные исключения наследуют BankingException и не являются checked")
    void shouldInheritBankingExceptionForAllDomainExceptions() {
        assertInstanceOf(BankingException.class, new InvalidAmountException("сумма"));
        assertInstanceOf(BankingException.class, new ProductClosedException("продукт"));
        assertInstanceOf(BankingException.class,
                new InsufficientFundsException(BigDecimal.TEN, BigDecimal.ONE));
        assertInstanceOf(RuntimeException.class, new BankingException("ошибка"));
    }
}
