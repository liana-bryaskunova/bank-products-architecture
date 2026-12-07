package io.github.bryaskunova.bank.model.enums;

/**
 * Валюта продукта. Количество знаков после запятой зависит от валюты,
 * поэтому хранится в самом перечислении, а не задаётся «магической» константой.
 */
public enum Currency {
    RUB(2),
    USD(2),
    EUR(2);

    private final int fractionDigits;

    Currency(int fractionDigits) {
        this.fractionDigits = fractionDigits;
    }

    /**
     * @return количество знаков после запятой, допустимое для сумм в этой валюте
     */
    public int getFractionDigits() {
        return fractionDigits;
    }
}
