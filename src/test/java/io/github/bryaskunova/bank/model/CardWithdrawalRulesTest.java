package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InsufficientFundsException;
import io.github.bryaskunova.bank.exception.InvalidAmountException;
import io.github.bryaskunova.bank.model.ProductFixtures.CardFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static io.github.bryaskunova.bank.model.ProductFixtures.DEFAULT_CURRENCY;
import static io.github.bryaskunova.bank.model.ProductFixtures.INITIAL_BALANCE;
import static io.github.bryaskunova.bank.model.ProductFixtures.PRODUCT_NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Списание: общие правила для всех карт и правила допустимости, зависящие от типа карты.
 */
class CardWithdrawalRulesTest {

    private static final String DEBIT = "DebitCard";
    private static final String CREDIT = "CreditCard";

    static Stream<Arguments> validWithdrawals() {
        return ProductFixtures.everyCardWith(List.of("0.01", "1", "50", "99.99", "1E+1"));
    }

    static Stream<Arguments> invalidAmounts() {
        return ProductFixtures.everyCardWith(Arrays.asList(
                new BigDecimal("0"), new BigDecimal("0.00"), new BigDecimal("-0.01"),
                new BigDecimal("-100"), new BigDecimal("0.001"), new BigDecimal("1.005"), null));
    }

    /**
     * Строки таблицы: тип карты, баланс, сумма списания, допустимо ли списание.
     * Дебетовые карты не уходят в минус, у кредитной карты лимита нет.
     */
    static Stream<Arguments> withdrawalRules() {
        Map<String, CardFactory> cards = ProductFixtures.cardFactories();
        Stream<Arguments> debitLike = Stream.of(DEBIT, ProductFixtures.FOREIGN_CARD).flatMap(type -> Stream.of(
                rule(type, cards, "100.00", "0.01", true),
                rule(type, cards, "100.00", "50.00", true),
                rule(type, cards, "100.00", "100.00", true),
                rule(type, cards, "100.00", "100.01", false),
                rule(type, cards, "0.00", "0.01", false),
                rule(type, cards, "0.00", "1000000.00", false)));
        Stream<Arguments> credit = Stream.of(
                rule(CREDIT, cards, "100.00", "50.00", true),
                rule(CREDIT, cards, "100.00", "100.00", true),
                rule(CREDIT, cards, "100.00", "100.01", true),
                rule(CREDIT, cards, "0.00", "0.01", true),
                rule(CREDIT, cards, "0.00", "1000000.00", true));
        return Stream.concat(debitLike, credit);
    }

    private static Arguments rule(String type, Map<String, CardFactory> cards,
                                  String balance, String amount, boolean allowed) {
        return Arguments.of(Named.of(type, cards.get(type)), balance, amount, allowed);
    }

    @ParameterizedTest(name = "{0}: списание {1}")
    @MethodSource("validWithdrawals")
    @DisplayName("Списание уменьшает баланс ровно на сумму списания")
    void shouldDecreaseBalanceByAmountWhenWithdraw(AbstractCard card, String amount) {
        BigDecimal value = new BigDecimal(amount);

        card.withdraw(value);

        BigDecimal expected = INITIAL_BALANCE.subtract(value).setScale(card.getCurrency().getFractionDigits());
        assertEquals(expected, card.getBalance());
    }

    @ParameterizedTest(name = "{0}: списание {1}")
    @MethodSource("invalidAmounts")
    @DisplayName("Ноль, отрицательная сумма, null и лишние знаки - InvalidAmountException, баланс не меняется")
    void shouldThrowInvalidAmountExceptionWhenWithdrawInvalidAmount(AbstractCard card, BigDecimal amount) {
        assertThrows(InvalidAmountException.class, () -> card.withdraw(amount));

        assertEquals(INITIAL_BALANCE, card.getBalance());
    }

    @ParameterizedTest(name = "{0}: баланс {1}, списание {2}, допустимо: {3}")
    @MethodSource("withdrawalRules")
    @DisplayName("Допустимость списания зависит от типа карты и суммы")
    void shouldApplyWithdrawalRuleOfCardType(CardFactory factory, String balance, String amount, boolean allowed) {
        BigDecimal initial = new BigDecimal(balance);
        BigDecimal value = new BigDecimal(amount);
        AbstractCard card = factory.create(PRODUCT_NAME, DEFAULT_CURRENCY, initial);

        if (allowed) {
            card.withdraw(value);
            assertEquals(initial.subtract(value), card.getBalance());
        } else {
            InsufficientFundsException exception =
                    assertThrows(InsufficientFundsException.class, () -> card.withdraw(value));
            assertEquals(value, exception.getRequested());
            assertEquals(initial, exception.getAvailable());
            assertEquals(initial, card.getBalance());
        }
    }
}
