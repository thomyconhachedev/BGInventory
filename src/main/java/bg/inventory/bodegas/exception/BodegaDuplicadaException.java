package bg.inventory.bodegas.exception;

public class BodegaDuplicadaException extends RuntimeException {
    public BodegaDuplicadaException(String nombre) {
        super("Ya existe una bodega con el nombre: " + nombre);
    }
}