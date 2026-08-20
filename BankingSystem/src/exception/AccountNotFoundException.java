package exception;

/**
 * Lançada quando se tenta operar sobre um número de conta
 * que não existe na base de dados do banco.
 */
public class AccountNotFoundException extends Exception {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
