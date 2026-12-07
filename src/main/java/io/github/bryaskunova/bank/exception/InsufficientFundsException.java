package io.github.bryaskunova.bank.exception;

import java.math.BigDecimal;

/**
 * Недостаточно средств для списания.
 */
public class InsufficientFundsException extends BankingException {

    private static final long serialVersionUID = 1L;

    private final BigDecimal requested;
    private final BigDecimal available;

    /**
     * @param requested запрошенная сумма
     * @param available доступный баланс на момент списания
     */
    public InsufficientFundsException(BigDecimal requested, BigDecimal available) {
        super("Недостаточно средств: баланс=" + available.toPlainString()
                + ", запрошено=" + requested.toPlainString());
        this.requested = requested;
        this.available = available;
    }

    public BigDecimal getRequested() {
        return requested;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
