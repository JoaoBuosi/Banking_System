package exception;

/**
 * Lançada quando o CPF não existe ou a senha informada
 * no login está incorreta.
 */
public class InvalidCredentialsException extends Exception {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
