package io.github.bryaskunova.bank.model;

import io.github.bryaskunova.bank.exception.InvalidAmountException;
import io.github.bryaskunova.bank.model.enums.Currency;

import java.math.BigDecimal;
import java.util.function.Supplier;

/**
 * Общая база продуктов: хранит название, валюту и баланс, проверяет суммы
 * и является единственным местом, где меняется баланс.
 * <p>
 * Потокобезопасность: состояние защищено одной приватной блокировкой.
 * Операции из нескольких шагов (проверка, затем изменение) выполняются
 * целиком под ней через {@link #runLocked(Runnable)} и {@link #callLocked(Supplier)}.
 * Блокировка не публикуется, поэтому внешний код не может на ней зависнуть.
 */
public abstract class AbstractProduct implements BankProduct, Replenishable {

    private final Object lock = new Object();
    private final String name;
    private final Currency currency;
    private BigDecimal balance;

    /**
     * @param name           название продукта, не пустое
     * @param currency       валюта продукта
     * @param initialBalance начальный баланс, не отрицательный, не более знаков после запятой, чем у валюты
     * @throws IllegalArgumentException если любой из аргументов некорректен
     */
    protected AbstractProduct(String name, Currency currency, BigDecimal initialBalance) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название продукта не должно быть пустым");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Валюта продукта не задана");
        }
        if (initialBalance == null) {
            throw new IllegalArgumentException("Начальный баланс не задан");
        }
        if (initialBalance.signum() < 0) {
            throw new IllegalArgumentException(
                    "Начальный баланс не может быть отрицательным: " + initialBalance.toPlainString());
        }
        if (!fitsCurrencyScale(currency, initialBalance)) {
            throw new IllegalArgumentException(
                    "Начальный баланс " + initialBalance.toPlainString()
                            + " содержит больше знаков после запятой, чем допускает валюта " + currency);
        }
        this.name = name;
        this.currency = currency;
        this.balance = initialBalance.setScale(currency.getFractionDigits());
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Currency getCurrency() {
        return currency;
    }

    @Override
    public BigDecimal getBalance() {
        synchronized (lock) {
            return balance;
        }
    }

    /**
     * Шаблон пополнения: проверка суммы, проверка состояния продукта, зачисление.
     * Метод {@code final}, чтобы подкласс не мог обойти проверки.
     */
    @Override
    public final void topUp(BigDecimal amount) {
        BigDecimal normalized = normalize(amount);
        runLocked(() -> {
            checkActive();
            credit(normalized);
        });
    }

    /**
     * Точка расширения: продукт может запретить операции в текущем состоянии,
     * выбросив исключение. По умолчанию ограничений нет.
     * Вызывается под блокировкой продукта.
     */
    protected void checkActive() {
    }

    /**
     * Проверяет сумму операции и приводит её к масштабу валюты.
     *
     * @throws InvalidAmountException если сумма не задана, не положительна
     *                                или имеет лишние знаки после запятой
     */
    protected final BigDecimal normalize(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Сумма операции не задана");
        }
        if (amount.signum() <= 0) {
            throw new InvalidAmountException(
                    "Сумма операции должна быть больше нуля: " + amount.toPlainString());
        }
        if (!fitsCurrencyScale(currency, amount)) {
            throw new InvalidAmountException(
                    "Сумма " + amount.toPlainString() + " содержит больше знаков после запятой, "
                            + "чем допускает валюта " + currency + " (" + currency.getFractionDigits() + ")");
        }
        return amount.setScale(currency.getFractionDigits());
    }

    /**
     * Увеличивает баланс. Проверки суммы и состояния делает вызывающий шаблон.
     */
    protected final void credit(BigDecimal amount) {
        synchronized (lock) {
            balance = balance.add(amount);
        }
    }

    /**
     * Уменьшает баланс. Проверки допустимости делает вызывающий шаблон
     * ({@code withdraw} у карт, {@code close} у вклада).
     */
    protected final void debit(BigDecimal amount) {
        synchronized (lock) {
            balance = balance.subtract(amount);
        }
    }

    /**
     * Выполняет действие под блокировкой продукта.
     */
    protected final void runLocked(Runnable action) {
        synchronized (lock) {
            action.run();
        }
    }

    /**
     * Выполняет действие под блокировкой продукта и возвращает его результат.
     */
    protected final <T> T callLocked(Supplier<T> action) {
        synchronized (lock) {
            return action.get();
        }
    }

    private static boolean fitsCurrencyScale(Currency currency, BigDecimal value) {
        return value.stripTrailingZeros().scale() <= currency.getFractionDigits();
    }
}
