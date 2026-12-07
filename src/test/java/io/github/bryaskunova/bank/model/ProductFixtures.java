package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.model.enums.Currency;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.provider.Arguments;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Общие данные для параметризованных тестов: фабрики всех продуктов
 * и генераторы наборов аргументов «каждый продукт × значения».
 * Новый продукт достаточно добавить в {@link #cardFactories()} или {@link #productFactories()},
 * и он автоматически попадёт во все общие проверки.
 */
final class ProductFixtures {

    static final String FOREIGN_CARD = "ForeignCurrencyDebitCard";
    static final String PRODUCT_NAME = "Тестовый продукт";
    static final Currency DEFAULT_CURRENCY = Currency.USD;
    static final BigDecimal INITIAL_BALANCE = new BigDecimal("100.00");

    private static final BigDecimal CREDIT_INTEREST_RATE = new BigDecimal("24.9");

    private ProductFixtures() {
    }

    @FunctionalInterface
    interface ProductFactory {
        AbstractProduct create(String name, Currency currency, BigDecimal initialBalance);
    }

    @FunctionalInterface
    interface CardFactory extends ProductFactory {
        @Override
        AbstractCard create(String name, Currency currency, BigDecimal initialBalance);
    }

    /**
     * @return фабрики карт по названию типа; порядок вставки сохраняется
     */
    static Map<String, CardFactory> cardFactories() {
        Map<String, CardFactory> factories = new LinkedHashMap<>();
        factories.put("DebitCard", DebitCard::new);
        factories.put(FOREIGN_CARD, ForeignCurrencyDebitCard::new);
        factories.put("CreditCard",
                (name, currency, balance) -> new CreditCard(name, currency, balance, CREDIT_INTEREST_RATE));
        return factories;
    }

    /**
     * @return фабрики всех продуктов по названию типа: карты и вклад
     */
    static Map<String, ProductFactory> productFactories() {
        Map<String, ProductFactory> factories = new LinkedHashMap<>(cardFactories());
        factories.put("Deposit", Deposit::new);
        return factories;
    }

    /**
     * Для каждого продукта и каждого значения: (новый продукт с балансом 100.00 USD, значение).
     */
    static Stream<Arguments> everyProductWith(Collection<?> values) {
        return productsWith(productFactories(), values);
    }

    /**
     * То же, что {@link #everyProductWith(Collection)}, но только для карт.
     */
    static Stream<Arguments> everyCardWith(Collection<?> values) {
        return productsWith(cardFactories(), values);
    }

    /**
     * Для каждого продукта и каждого значения: (фабрика продукта, значение).
     * Нужен, когда сам аргумент влияет на создание продукта.
     */
    static Stream<Arguments> everyFactoryWith(Collection<?> values) {
        return productFactories().entrySet().stream()
                .flatMap(entry -> values.stream()
                        .map(value -> Arguments.of(Named.of(entry.getKey(), entry.getValue()), value)));
    }

    /**
     * Для каждого продукта и каждой валюты: (фабрика продукта, валюта).
     * Валютная карта в рублях недопустима по правилам продукта, поэтому такая пара пропускается.
     */
    static Stream<Arguments> everyFactoryAndCurrency() {
        return productFactories().entrySet().stream()
                .flatMap(entry -> Stream.of(Currency.values())
                        .filter(currency -> !(FOREIGN_CARD.equals(entry.getKey()) && currency == Currency.RUB))
                        .map(currency -> Arguments.of(Named.of(entry.getKey(), entry.getValue()), currency)));
    }

    /**
     * Для каждого продукта: только фабрика.
     */
    static Stream<Arguments> everyFactory() {
        return productFactories().entrySet().stream()
                .map(entry -> Arguments.of(Named.of(entry.getKey(), entry.getValue())));
    }

    private static Stream<Arguments> productsWith(Map<String, ? extends ProductFactory> factories,
                                                  Collection<?> values) {
        return factories.entrySet().stream()
                .flatMap(entry -> values.stream()
                        .map(value -> Arguments.of(
                                Named.of(entry.getKey(), newProduct(entry.getValue())), value)));
    }

    private static AbstractProduct newProduct(ProductFactory factory) {
        return factory.create(PRODUCT_NAME, DEFAULT_CURRENCY, INITIAL_BALANCE);
    }
}
