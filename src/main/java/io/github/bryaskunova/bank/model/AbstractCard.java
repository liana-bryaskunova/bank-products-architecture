package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InsufficientFundsException;
import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;

/**
 * Общая база карт: добавляет списание. Различие карт сведено к одному правилу
 * {@link #isWithdrawalAllowed(BigDecimal)}.
 */
public abstract class AbstractCard extends AbstractProduct implements Withdrawable {

    protected AbstractCard(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
    }

    /**
     * Шаблон списания: проверка суммы, состояния, правила карты, затем списание.
     * Весь блок проверки и списания выполняется под блокировкой,
     * иначе два параллельных списания могли бы пройти проверку по одному и тому же балансу.
     */
    @Override
    public final void withdraw(BigDecimal amount) {
        BigDecimal normalized = normalize(amount);
        runLocked(() -> {
            checkActive();
            if (!isWithdrawalAllowed(normalized)) {
                throw new InsufficientFundsException(normalized, getBalance());
            }
            debit(normalized);
        });
    }

    /**
     * Правило карты: можно ли списать сумму при текущем балансе.
     * Вызывается под блокировкой, баланс читается через {@link #getBalance()}.
     *
     * @param amount проверенная сумма списания в масштабе валюты
     */
    protected abstract boolean isWithdrawalAllowed(BigDecimal amount);
}
