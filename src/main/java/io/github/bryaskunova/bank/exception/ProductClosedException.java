package io.github.bryaskunova.bank.exception;

/**
 * Операция недоступна, потому что продукт уже закрыт.
 */
public class ProductClosedException extends BankingException {

    private static final long serialVersionUID = 1L;

    /**
     * @param productName название закрытого продукта
     */
    public ProductClosedException(String productName) {
        super("Продукт '" + productName + "' закрыт: операции недоступны");
    }
}
