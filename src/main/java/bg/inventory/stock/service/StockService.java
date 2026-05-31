package bg.inventory.stock.service;

import bg.inventory.stock.config.BodegaClient;
import bg.inventory.stock.config.ProductoClient;
import bg.inventory.stock.dto.request.CreateStockRequest;
import bg.inventory.stock.dto.response.StockResponse;
import bg.inventory.stock.exception.BodegaNotFoundException;
import bg.inventory.stock.exception.ProductoNotFoundException;
import bg.inventory.stock.exception.StockInsuficienteException;
import bg.inventory.stock.exception.StockNotFoundException;
import bg.inventory.stock.model.Stock;
import bg.inventory.stock.repository.IStockRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final IStockRepository stockRepository;
    private final ProductoClient productoClient;
    private final BodegaClient bodegaClient;

    // Crear stock
    public StockResponse createStock(CreateStockRequest request){
        log.info("Creando nuevo stock.");
        if(stockRepository.existsByIdProdAndIdBod(request.getIdProd(), request.getIdBod())){
            log.warn("Intento de registro de stock con combinacion de id's ya existente.");
            throw new RuntimeException("Ya existe stock para este producto en esta bodega.");
        }
        if(!productoClient.existeProductoId(request.getIdProd())){
            log.warn("Producto con id {}, no existe.", request.getIdProd());
            throw new ProductoNotFoundException(request.getIdProd());
        }
        if(!bodegaClient.existeBodegaId(request.getIdBod())){
            log.warn("Bodega con id {}, no existe.", request.getIdBod());
            throw new BodegaNotFoundException(request.getIdBod());
        }
        Stock stock = Stock.builder()
                .cantidad(request.getCantidad())
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .activo(true)
                .build();
        Stock stockSaved = stockRepository.save(stock);
        log.info("Stock creado exitosamente con id: {}", stockSaved.getId());
        return StockResponse.builder()
                .id(stockSaved.getId())
                .cantidad(stockSaved.getCantidad())
                .idProd(stockSaved.getIdProd())
                .idBod(stockSaved.getIdBod())
                .activo(true)
                .build();
    }
    // Todo el stock
    public List<StockResponse> getAllStock(){
        log.info("Mostrando todos los stock creados.");
        return stockRepository.findAll()
                .stream()
                .map(stock -> StockResponse.builder()
                        .id(stock.getId())
                        .cantidad(stock.getCantidad())
                        .idProd(stock.getIdProd())
                        .idBod(stock.getIdBod())
                        .activo(stock.getActivo())
                        .build())
                .collect(Collectors.toList());
    }
    // Todo stock activo
    public List<StockResponse> findByActivoTrue(){
        log.info("Mostrando todos los stock disponibles.");
        return stockRepository.findByActivoTrue()
                .stream()
                .map(stock -> StockResponse.builder()
                        .id(stock.getId())
                        .cantidad(stock.getCantidad())
                        .idProd(stock.getIdProd())
                        .idBod(stock.getIdBod())
                        .activo(stock.getActivo())
                        .build())
                .collect(Collectors.toList());
    }
    // Stock por id
    public StockResponse getById(Long id){
        log.info("Buscando stock con id: {}.", id);
        Stock stock = stockRepository.findById(id).orElseThrow(() -> {
            log.warn("Stock no encontrado con el id: {}", id);
            return new StockNotFoundException(id);
        });
        return StockResponse.builder()
                .id(stock.getId())
                .cantidad(stock.getCantidad())
                .idProd(stock.getIdProd())
                .idBod(stock.getIdBod())
                .activo(stock.getActivo())
                .build();
    }
    public StockResponse getByIdActivo(Long id){
        log.info("Buscando stock con id: {}.", id);
        Stock stock = stockRepository.findByIdAndActivoTrue(id).orElseThrow(() -> {
            log.warn("Stock no encontrado con el id: {}", id);
            return new StockNotFoundException(id);
        });
        return StockResponse.builder()
                .id(stock.getId())
                .cantidad(stock.getCantidad())
                .idProd(stock.getIdProd())
                .idBod(stock.getIdBod())
                .activo(stock.getActivo())
                .build();
    }
    // Stock por producto
    public List<StockResponse> getByProduct(Long idProd){
        log.info("Buscando todos los stock de un producto en todas las bodegas disponibles.");
        return stockRepository.findStocksByIdProd(idProd)
                        .stream()
                        .map(stock -> StockResponse.builder()
                                .id(stock.getId())
                                .cantidad(stock.getCantidad())
                                .idProd(stock.getIdProd())
                                .idBod(stock.getIdBod())
                                .build())
                .collect(Collectors.toList());
    }
    // Stock por bodega
    public List<StockResponse> getByBod(Long idBod){
        log.info("Buscando todos los stock de productos en una bodega.");
        return stockRepository.findStocksByIdBod(idBod)
                .stream()
                .map(stock -> StockResponse.builder()
                        .id(stock.getId())
                        .cantidad(stock.getCantidad())
                        .idProd(stock.getIdProd())
                        .idBod(stock.getIdBod())
                        .build())
                .collect(Collectors.toList());
    }
    // Stock por producto y bodega
    public StockResponse getByProdBod(Long idProd, Long idBod){
        log.info("Buscando stock con id de producto: {} y id bodega: {}", idProd, idBod);
        Stock stock = stockRepository.findByIdProdAndIdBod(idProd, idBod).orElseThrow(() -> {
                log.warn("Stock no encontrado con id producto {} y id bodega: {}", idProd, idBod);
                return new StockNotFoundException(idProd, idBod);
        });
        log.info("Stock encontrado con id: {}", stock.getId());
        return StockResponse.builder()
                .id(stock.getId())
                .cantidad(stock.getCantidad())
                .idProd(stock.getIdProd())
                .idBod(stock.getIdBod())
                .build();
    }
    // actualizar Stock
    @Transactional
    public StockResponse updateStock(Long idProd, Long idBod, int delta){
        log.info("Buscando stock para actualizar.");
        Stock stock = stockRepository.findByIdProdAndIdBod(idProd, idBod).orElseThrow(() -> {
            log.warn("Stock no encontrado con id producto {} y id bodega: {}", idProd, idBod);
            return new StockNotFoundException(idProd, idBod);
        });
        int nuevaCant = stock.getCantidad() + delta;
        if (nuevaCant < 0) {
            throw new StockInsuficienteException(idProd, stock.getCantidad(), Math.abs(delta));
        }
        log.info("Guardando nueva cantidad de stock en el stock: {}", stock.getId() );
        stock.setCantidad(nuevaCant);
        Stock stockAct = stockRepository.save(stock);
        log.info("Stock con id: {} actualizado correctamente", stockAct.getId());
        return StockResponse.builder()
                .id(stockAct.getId())
                .cantidad(stockAct.getCantidad())
                .idProd(stockAct.getIdProd())
                .idBod(stockAct.getIdBod())
                .build();
    }
    // Eliminar Stock
    public String deleteStock(Long id){
        log.info("Iniciando el proceso de inhabilitar un stock.");
        Stock stock = stockRepository.findById(id).orElseThrow(() -> {
            log.warn("Stock no encontrado con el id: {}", id);
            return new StockNotFoundException(id);
        });
        stock.setActivo(false);
        log.info("Stock con id: {}, inhabilitado correctamente", stock.getId());
        stockRepository.save(stock);
        return "Stock inhabilitado correctamente";
    }
    //Obtener stock
    public Integer obtenerStock(Long idProd, Long idBod) {
        return stockRepository
                .findByIdProdAndIdBod(idProd, idBod)
                .map(Stock::getCantidad)
                .orElseThrow(() -> new StockNotFoundException(idProd, idBod));
    }
}
