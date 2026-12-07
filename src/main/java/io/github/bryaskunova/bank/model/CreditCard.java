package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;

/**
 * Кредитная карта. Баланс знаковый: отрицательное значение - потраченные заёмные средства.
 * Допущение: кредитный лимит не установлен, списание разрешено всегда (см. README).
 * Проценты не начисляются: ставка хранится только как данные.
 */
public class CreditCard extends AbstractCard {

    private final BigDecimal interestRate;

    /**
     * @param interestRate годовая процентная ставка в процентах (например, 24.9), не отрицательная
     * @throws IllegalArgumentException если ставка не задана или отрицательна либо остальные аргументы некорректны
     */
    public CreditCard(String name, Currency currency, BigDecimal initialBalance, BigDecimal interestRate) {
        super(name, currency, initialBalance);
        if (interestRate == null) {
            throw new IllegalArgumentException("Процентная ставка не задана");
        }
        if (interestRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Процентная ставка не может быть отрицательной: " + interestRate.toPlainString());
        }
        this.interestRate = interestRate;
    }

    /**
     * @return годовая процентная ставка в процентах
     */
    public BigDecimal getInterestRate() {
        return interestRate;
    }

    /**
     * @return задолженность: {@code max(0, -баланс)}, в масштабе валюты
     */
    public BigDecimal getDebt() {
        BigDecimal balance = getBalance();
        if (balance.signum() < 0) {
            return balance.negate();
        }
        return BigDecimal.ZERO.setScale(getCurrency().getFractionDigits());
    }

    @Override
    protected boolean isWithdrawalAllowed(BigDecimal amount) {
        return true;
    }
}
