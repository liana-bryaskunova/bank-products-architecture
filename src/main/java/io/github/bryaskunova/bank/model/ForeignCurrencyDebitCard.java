package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;

/**
 * Валютная дебетовая карта: дебетовая карта в одной валюте, отличной от RUB.
 * Допущение: больше ничем от обычной дебетовой карты не отличается
 * (подробности и вопрос заказчику - в README).
 */
public class ForeignCurrencyDebitCard extends DebitCard {

    /**
     * @throws IllegalArgumentException если валюта карты - RUB или остальные аргументы некорректны
     */
    public ForeignCurrencyDebitCard(String name, Currency currency, BigDecimal initialBalance) {
        super(name, requireForeign(currency), initialBalance);
    }

    private static Currency requireForeign(Currency currency) {
        if (currency == Currency.RUB) {
            throw new IllegalArgumentException("Валютная карта не может быть в рублях");
        }
        return currency;
    }
}
