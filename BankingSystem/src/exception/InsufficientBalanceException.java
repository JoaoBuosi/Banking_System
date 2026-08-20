package exception;

/**
 * Lançada quando uma operação de saque/transferência
 * excede o saldo (ou limite) disponível na conta.
 */
public class InsufficientBalanceException extends Exception {

    public InsufficientBalanceException(String message) {
        super(message);
    }
}
