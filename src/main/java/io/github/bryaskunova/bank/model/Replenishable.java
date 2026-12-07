package io.github.bryaskunova.bank.model;

import java.math.BigDecimal;

/**
 * Продукт, который можно пополнить.
 */
public interface Replenishable {

    /**
     * @param amount сумма пополнения, строго больше нуля
     * @throws io.github.bryaskunova.bank.exception.InvalidAmountException если сумма некорректна
     * @throws io.github.bryaskunova.bank.exception.ProductClosedException если продукт закрыт
     */
    void topUp(BigDecimal amount);
}
