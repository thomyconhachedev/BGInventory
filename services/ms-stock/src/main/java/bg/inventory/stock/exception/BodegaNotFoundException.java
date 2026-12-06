package bg.inventory.stock.exception;

public class BodegaNotFoundException extends RuntimeException{
    public BodegaNotFoundException(Long id) {
        super("Bodega con id " + id + " no encontrado");
    }
}
