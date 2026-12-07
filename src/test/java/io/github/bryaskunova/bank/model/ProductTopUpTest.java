package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InvalidAmountException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static io.github.bryaskunova.bank.model.ProductFixtures.INITIAL_BALANCE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Пополнение работает одинаково у всех продуктов: общие правила живут в {@code AbstractProduct}.
 */
class ProductTopUpTest {

    static Stream<Arguments> validAmounts() {
        return ProductFixtures.everyProductWith(
                List.of("0.01", "1", "99.99", "100.5", "1E+2", "1000000.000"));
    }

    static Stream<Arguments> invalidAmounts() {
        return ProductFixtures.everyProductWith(Arrays.asList(
                new BigDecimal("0"), new BigDecimal("0.00"), new BigDecimal("-0.01"),
                new BigDecimal("-100"), new BigDecimal("0.001"), new BigDecimal("1.005"), null));
    }

    @ParameterizedTest(name = "{0}: пополнение на {1}")
    @MethodSource("validAmounts")
    @DisplayName("Пополнение увеличивает баланс ровно на сумму пополнения, включая минимальную сумму 0.01")
    void shouldIncreaseBalanceByAmountWhenTopUp(AbstractProduct product, String amount) {
        BigDecimal value = new BigDecimal(amount);

        product.topUp(value);

        BigDecimal expected = INITIAL_BALANCE.add(value).setScale(product.getCurrency().getFractionDigits());
        assertEquals(expected, product.getBalance());
    }

    @ParameterizedTest(name = "{0}: пополнение на {1}")
    @MethodSource("invalidAmounts")
    @DisplayName("Ноль, отрицательная сумма, null и лишние знаки - InvalidAmountException, баланс не меняется")
    void shouldThrowInvalidAmountExceptionWhenTopUpInvalidAmount(AbstractProduct product, BigDecimal amount) {
        assertThrows(InvalidAmountException.class, () -> product.topUp(amount));

        assertEquals(INITIAL_BALANCE, product.getBalance());
    }
}
