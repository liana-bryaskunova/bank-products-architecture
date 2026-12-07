package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InsufficientFundsException;
import io.github.bryaskunova.bank.model.ProductFixtures.ProductFactory;
import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Доказательство расширяемости: код работает с продуктами через базовые типы,
 * а новый продукт добавляется отдельным классом без правок существующих.
 */
class ProductPolymorphismTest {

    static Stream<Arguments> products() {
        return ProductFixtures.everyFactory();
    }

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Test
    @DisplayName("Кредитная карта работает через ссылку на BankProduct")
    void shouldWorkThroughBankProductReferenceWhenProductIsCreditCard() {
        BankProduct product = new CreditCard("Кредитная", Currency.RUB, amount("100"), amount("20"));

        assertEquals("Кредитная", product.getName());
        assertEquals(Currency.RUB, product.getCurrency());
        assertEquals(amount("100.00"), product.getBalance());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("products")
    @DisplayName("Любой продукт работает через BankProduct и пополняется через Replenishable")
    void shouldWorkThroughBaseTypesForEveryProduct(ProductFactory factory) {
        BankProduct product = factory.create("Продукт", Currency.EUR, amount("10"));
        Replenishable replenishable = (Replenishable) product;

        replenishable.topUp(amount("5.5"));

        assertEquals("Продукт", product.getName());
        assertEquals(Currency.EUR, product.getCurrency());
        assertEquals(amount("15.50"), product.getBalance());
    }

    @Test
    @DisplayName("Новый продукт добавляется отдельным классом и сразу работает по общим правилам")
    void shouldSupportNewProductWithoutChangingExistingClasses() {
        PrepaidCard card = new PrepaidCard("Предоплаченная", Currency.RUB, amount("1000"), amount("300"));

        card.withdraw(amount("300"));
        assertEquals(amount("700.00"), card.getBalance());

        assertThrows(InsufficientFundsException.class, () -> card.withdraw(amount("300.01")));
        assertEquals(amount("700.00"), card.getBalance());
    }

    /**
     * Пример нового продукта: карта с лимитом на одну операцию. Меняет только правило списания.
     */
    private static final class PrepaidCard extends AbstractCard {

        private final BigDecimal limitPerOperation;

        PrepaidCard(String name, Currency currency, BigDecimal initialBalance, BigDecimal limitPerOperation) {
            super(name, currency, initialBalance);
            this.limitPerOperation = limitPerOperation;
        }

        @Override
        protected boolean isWithdrawalAllowed(BigDecimal amount) {
            return amount.compareTo(limitPerOperation) <= 0 && getBalance().compareTo(amount) >= 0;
        }
    }
}
