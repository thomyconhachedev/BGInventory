package bg.inventory.user.exception;

public class RolInvalidoException extends RuntimeException {
    public RolInvalidoException(String rol) {
        super("El rol " + rol + " no es válido");
    }
}
