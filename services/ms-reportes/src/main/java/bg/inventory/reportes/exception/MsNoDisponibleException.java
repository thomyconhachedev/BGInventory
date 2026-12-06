package bg.inventory.reportes.exception;

public class MsNoDisponibleException extends RuntimeException {
    public MsNoDisponibleException(String ms) {
        super("El microservicio " + ms + " no está disponible");
    }
}
