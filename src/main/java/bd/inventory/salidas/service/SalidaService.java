package bd.inventory.salidas.service;

import bd.inventory.salidas.config.BodegasClient;
import bd.inventory.salidas.config.ProductoClient;
import bd.inventory.salidas.config.ProveedoresClient;
import bd.inventory.salidas.config.StockClient;
import bd.inventory.salidas.dto.request.CreateSalidaRequest;
import bd.inventory.salidas.dto.request.UpdateStockRequest;
import bd.inventory.salidas.dto.response.SalidaResponse;
import bd.inventory.salidas.model.Salida;
import bd.inventory.salidas.repository.ISalidaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalidaService {

    private final ISalidaRepository salidaRepository;
    private final StockClient stockClient;
    private final BodegasClient bodegasClient;
    private final ProductoClient productoClient;
    private final ProveedoresClient proveedoresClient;

    //Crear salida
    @Transactional
    public SalidaResponse crearSalida(CreateSalidaRequest request){
        log.info("Registrando salida | producto: {} | bodega: {} | cantidad: {}", request.getIdProd(), request.getIdBod(), request.getCantidadSalida());

        if (!bodegasClient.buscarBodega(request.getIdBod())) {
            throw new RuntimeException(
                    "Bodega no encontrada con id: " + request.getIdBod()
            );
        }

        if (!productoClient.buscarProducto(request.getIdProd())) {
            throw new RuntimeException(
                    "Producto no encontrado con id: " + request.getIdProd()
            );
        }

        if (!proveedoresClient.buscarProveedor(request.getIdProv())) {
            throw new RuntimeException(
                    "Proveedor no encontrado con id: " + request.getIdProv()
            );
        }

        int stockActual = stockClient.obtenerStock(
                request.getIdProd(),
                request.getIdBod()
        );

        if (stockActual < request.getCantidadSalida()) {
            log.warn("Stock insuficiente | producto: {} | bodega: {} | stock: {} | solicitado: {}",
                    request.getIdProd(), request.getIdBod(), stockActual, request.getCantidadSalida());
            throw new IllegalStateException("Stock insuficiente");
        }

        Salida salida = Salida.builder()
                .fechaSalida(LocalDateTime.now().toString())
                .cantidadSalida(request.getCantidadSalida())
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .idProv(request.getIdProv())
                .build();

        Salida saved = salidaRepository.save(salida);
        log.info("Salida registrada | idSalida: {}", saved.getIdSalida());

        stockClient.updateStock(UpdateStockRequest.builder()
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .delta(-request.getCantidadSalida())
                .build());

        return SalidaResponse.builder()
                .idSalida(saved.getIdSalida())
                .fechaSalida(saved.getFechaSalida())
                .cantidadSalida(saved.getCantidadSalida())
                .idProd(saved.getIdProd())
                .idBod(saved.getIdBod())
                .idProv(saved.getIdProv())
                .build();
    }
    //Mostrar Salidas
    public List<SalidaResponse> mostrarSalidas(){
        log.info("Obteniendo listado completo de salidas");
        return salidaRepository.findAll()
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar salida por id
    public SalidaResponse mostrarSalidaId(Long id){
        log.info("Buscando salida por id: {}", id);

        Salida salida = salidaRepository.findById(id).orElseThrow(() -> {
                    log.warn("Salida no encontrada con id: {}", id);
                    return new RuntimeException("Salida no encontrada");
                });

        return SalidaResponse.builder()
                .idSalida(salida.getIdSalida())
                .fechaSalida(salida.getFechaSalida())
                .cantidadSalida(salida.getCantidadSalida())
                .idProd(salida.getIdProd())
                .idBod(salida.getIdBod())
                .idProv(salida.getIdProv())
                .build();
    }
    //Mostrar salidas por producto
    public List<SalidaResponse> mostrarSalidasIdProd(Long idProd){
        log.info("Buscando salidas por producto | idProd: {}", idProd);
        return salidaRepository.findAllByIdProd(idProd)
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar salidas por bodega
    public List<SalidaResponse> mostrarSalidasIdBod(Long idBod){
        log.info("Buscando salidas por bodega | idBod: {}", idBod);

        return salidaRepository.findAllByIdBod(idBod)
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar salidas por proveedor
    public List<SalidaResponse> mostrarSalidasIdProv(Long idProv){
        log.info("Buscando salidas por proveedor | idProv: {}", idProv);

        return salidaRepository.findAllByIdProv(idProv)
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Eliminar salida por id
    @Transactional
    public String eliminarSalida(Long id){

        log.info("Eliminando salida y revirtiendo stock | idSalida: {}", id);

        Salida salida = salidaRepository.findByIdSalida(id).orElseThrow(() -> {
                    log.warn("No se pudo eliminar. Salida no encontrada | id: {}", id);
                    return new RuntimeException("Salida no encontrada");
                });

        log.info("Revirtiendo stock de salida | producto: {} | bodega: {} | cantidad: {}",
                salida.getIdProd(), salida.getIdBod(), salida.getCantidadSalida());

        stockClient.updateStock(UpdateStockRequest.builder()
                .idProd(salida.getIdProd())
                .idBod(salida.getIdBod())
                .delta(salida.getCantidadSalida())
                .build());

        salidaRepository.removeByIdSalida(id);

        log.info("Salida eliminada correctamente | idSalida: {}", id);

        return "Salida eliminada exitosamente";
    }
}