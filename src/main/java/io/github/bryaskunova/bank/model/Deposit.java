package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.ProductClosedException;
import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;

/**
 * Вклад: пополнение, баланс и закрытие. Списания нет.
 * После закрытия баланс равен нулю, а пополнение и повторное закрытие запрещены.
 */
public class Deposit extends AbstractProduct {

    // Читается и пишется только под блокировкой продукта (runLocked/callLocked)
    private boolean closed;

    public Deposit(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
    }

    /**
     * Закрывает вклад.
     *
     * @return сумма к выплате - баланс на момент закрытия
     * @throws ProductClosedException если вклад уже закрыт
     */
    public BigDecimal close() {
        return callLocked(() -> {
            checkActive();
            BigDecimal payout = getBalance();
            debit(payout);
            closed = true;
            return payout;
        });
    }

    /**
     * @return {@code true}, если вклад закрыт
     */
    public boolean isClosed() {
        return callLocked(() -> closed);
    }

    @Override
    protected void checkActive() {
        if (closed) {
            throw new ProductClosedException(getName());
        }
    }
}
