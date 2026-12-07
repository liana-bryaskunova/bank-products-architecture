package io.github.bryaskunova.bank.model;

import java.math.BigDecimal;

/**
 * Продукт, с которого можно списать средства.
 * Вклад этот интерфейс не реализует: списание для него недоступно.
 */
public interface Withdrawable {

    /**
     * @param amount сумма списания, строго больше нуля
     * @throws io.github.bryaskunova.bank.exception.InvalidAmountException если сумма некорректна
     * @throws io.github.bryaskunova.bank.exception.InsufficientFundsException если средств недостаточно
     */
    void withdraw(BigDecimal amount);
}
