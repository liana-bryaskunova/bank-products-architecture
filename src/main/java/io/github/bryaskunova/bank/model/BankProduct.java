package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;

/**
 * Минимальный контракт любого банковского продукта.
 * Клиентский код и тесты работают с продуктами через этот интерфейс.
 */
public interface BankProduct {

    /**
     * @return название продукта
     */
    String getName();

    /**
     * @return валюта продукта, не меняется после создания
     */
    Currency getCurrency();

    /**
     * @return текущий баланс со знаком; масштаб равен количеству знаков валюты
     */
    BigDecimal getBalance();
}
