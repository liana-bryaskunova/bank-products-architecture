package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.ProductFixtures.ProductFactory;
import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static io.github.bryaskunova.bank.model.ProductFixtures.DEFAULT_CURRENCY;
import static io.github.bryaskunova.bank.model.ProductFixtures.INITIAL_BALANCE;
import static io.github.bryaskunova.bank.model.ProductFixtures.PRODUCT_NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Создание продуктов: допустимые валюты и граничные начальные балансы, недопустимые аргументы.
 */
class ProductCreationTest {

    static Stream<Arguments> productsAndCurrencies() {
        return ProductFixtures.everyFactoryAndCurrency();
    }

    static Stream<Arguments> validInitialBalances() {
        return ProductFixtures.everyFactoryWith(List.of("0", "0.00", "0.01", "12.5", "1E+2"));
    }

    static Stream<Arguments> invalidInitialBalances() {
        return ProductFixtures.everyFactoryWith(Arrays.asList(
                null, new BigDecimal("-0.01"), new BigDecimal("-100"), new BigDecimal("1.001")));
    }

    static Stream<Arguments> invalidNames() {
        return ProductFixtures.everyFactoryWith(Arrays.asList(null, "", "   "));
    }

    static Stream<Arguments> products() {
        return ProductFixtures.everyFactory();
    }

    @ParameterizedTest(name = "{0} в валюте {1}")
    @MethodSource("productsAndCurrencies")
    @DisplayName("Продукт создаётся с любой допустимой валютой и хранит переданные параметры")
    void shouldCreateProductWithAnyCurrency(ProductFactory factory, Currency currency) {
        AbstractProduct product = factory.create(PRODUCT_NAME, currency, new BigDecimal("12.5"));

        assertEquals(PRODUCT_NAME, product.getName());
        assertEquals(currency, product.getCurrency());
        assertEquals(new BigDecimal("12.5").setScale(currency.getFractionDigits()), product.getBalance());
    }

    @ParameterizedTest(name = "{0}: начальный баланс {1}")
    @MethodSource("validInitialBalances")
    @DisplayName("Начальный баланс от нуля принимается и приводится к масштабу валюты")
    void shouldCreateProductWhenInitialBalanceIsValid(ProductFactory factory, String balance) {
        AbstractProduct product = factory.create(PRODUCT_NAME, DEFAULT_CURRENCY, new BigDecimal(balance));

        BigDecimal expected = new BigDecimal(balance).setScale(DEFAULT_CURRENCY.getFractionDigits());
        assertEquals(expected, product.getBalance());
    }

    @ParameterizedTest(name = "{0}: начальный баланс {1}")
    @MethodSource("invalidInitialBalances")
    @DisplayName("Отсутствующий, отрицательный или слишком точный начальный баланс - IllegalArgumentException")
    void shouldThrowIllegalArgumentExceptionWhenInitialBalanceIsInvalid(ProductFactory factory, BigDecimal balance) {
        assertThrows(IllegalArgumentException.class,
                () -> factory.create(PRODUCT_NAME, DEFAULT_CURRENCY, balance));
    }

    @ParameterizedTest(name = "{0}: название ''{1}''")
    @MethodSource("invalidNames")
    @DisplayName("Пустое или отсутствующее название - IllegalArgumentException")
    void shouldThrowIllegalArgumentExceptionWhenNameIsBlankOrNull(ProductFactory factory, String name) {
        assertThrows(IllegalArgumentException.class,
                () -> factory.create(name, DEFAULT_CURRENCY, INITIAL_BALANCE));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("products")
    @DisplayName("Отсутствующая валюта - IllegalArgumentException")
    void shouldThrowIllegalArgumentExceptionWhenCurrencyIsNull(ProductFactory factory) {
        assertThrows(IllegalArgumentException.class,
                () -> factory.create(PRODUCT_NAME, null, INITIAL_BALANCE));
    }
}
