package bg.inventory.stock.exception;

public class CombinacionExistenteException extends RuntimeException{
    public CombinacionExistenteException(Long idBod, Long idProd) {
        super("Ya existe un stock para la bodega: " + idBod + ", y el producto: " + idProd);
    }
}
