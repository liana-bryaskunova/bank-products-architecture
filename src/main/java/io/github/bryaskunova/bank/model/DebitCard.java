package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;

/**
 * Дебетовая карта: списывать можно не больше, чем есть на балансе.
 */
public class DebitCard extends AbstractCard {

    public DebitCard(String name, Currency currency, BigDecimal initialBalance) {
        super(name, currency, initialBalance);
    }

    @Override
    protected boolean isWithdrawalAllowed(BigDecimal amount) {
        return getBalance().compareTo(amount) >= 0;
    }
}
