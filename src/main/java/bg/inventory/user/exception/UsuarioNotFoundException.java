package bg.inventory.user.exception;

public class UsuarioNotFoundException extends RuntimeException {
    public UsuarioNotFoundException(Long id) {
        super("Usuario con id " + id + " no encontrado");
    }
    public UsuarioNotFoundException(String email) {
        super("Usuario con email " + email + " no encontrado");
    }
}