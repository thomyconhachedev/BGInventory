package bg.inventory.bodegas.exception;

public class BodegaNotFoundException extends RuntimeException {
    public BodegaNotFoundException(Long id) {
        super("Bodega con id " + id + " no encontrada");
    }
    public BodegaNotFoundException(String nombre) {
        super("Bodega con nombre " + nombre + " no encontrada");
    }
}
