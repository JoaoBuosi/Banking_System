package exception;

/**
 * Lançada ao tentar cadastrar um cliente cujo CPF
 * já está registrado no sistema.
 */
public class ClientAlreadyExistsException extends Exception {

    public ClientAlreadyExistsException(String message) {
        super(message);
    }
}
