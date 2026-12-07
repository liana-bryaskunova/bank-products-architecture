package io.github.bryaskunova.bank.exception;

/**
 * Сумма операции некорректна: не задана, не положительна
 * или содержит больше знаков после запятой, чем допускает валюта.
 */
public class InvalidAmountException extends BankingException {

    private static final long serialVersionUID = 1L;

    public InvalidAmountException(String message) {
        super(message);
    }
}
