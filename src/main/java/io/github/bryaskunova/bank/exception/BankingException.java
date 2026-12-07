package io.github.bryaskunova.bank.exception;

/**
 * Базовое исключение предметной области. Позволяет вызывающему коду
 * перехватить все ошибки банковских операций одним типом.
 */
public class BankingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BankingException(String message) {
        super(message);
    }
}
