package bd.inventory.entradas.service;

import bd.inventory.entradas.client.StockClient;
import bd.inventory.entradas.dto.request.CreateEntradaRequest;
import bd.inventory.entradas.dto.request.UpdateStockRequest;
import bd.inventory.entradas.dto.response.EntradaResponse;
import bd.inventory.entradas.model.Entrada;
import bd.inventory.entradas.repository.IEntradaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntradaService {

    private final IEntradaRepository entradaRepository;
    private final StockClient stockClient;

    // Crear entrada
    @Transactional
    public EntradaResponse crearEntrada(CreateEntradaRequest request) {
        log.info("Registrando nueva entrada | producto: {} | bodega: {} | cantidad: {}", request.getIdProd(), request.getIdBod(), request.getCantidadEntrada());
        log.info("Validando datos de la petición.");
        validarExistencias(request);
        Entrada entrada = Entrada.builder()
                .fechaEntrada(String.valueOf(LocalDateTime.now()))
                .cantidadEntrada(request.getCantidadEntrada())
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .idProv(request.getIdProv())
                .build();
        Entrada saved = entradaRepository.save(entrada);
        log.info("Entrada guardada correctamente | idEntrada: {}", saved.getIdEntrada());

        log.info("Actualizando stock por entrada registrada | producto: {} | bodega: {}", request.getIdProd(), request.getIdBod());

        stockClient.updateStock(UpdateStockRequest.builder()
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .delta(request.getCantidadEntrada())
                .build());

        return EntradaResponse.builder()
                .idEntrada(saved.getIdEntrada())
                .fechaEntrada(saved.getFechaEntrada())
                .cantidadEntrada(saved.getCantidadEntrada())
                .idProd(saved.getIdProd())
                .idBod(saved.getIdBod())
                .idProv(saved.getIdProv())
                .build();
    }

    //Mostrar todas las entradas
    public List<EntradaResponse> mostrarEntradas() {
        log.info("Obteniendo listado completo de entradas");
        return entradaRepository.findAll()
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }

    //Mostrar por id
    public EntradaResponse buscarPorId(Long id) {
        log.info("Buscando entrada por id: {}", id);

        Entrada entrada = entradaRepository.findById(id).orElseThrow(() -> {
                    log.warn("Entrada no encontrada con id: {}", id);
                    return new RuntimeException("Entrada no encontrada");
                });
        return EntradaResponse.builder()
                .idEntrada(entrada.getIdEntrada())
                .fechaEntrada(entrada.getFechaEntrada())
                .cantidadEntrada(entrada.getCantidadEntrada())
                .idProd(entrada.getIdProd())
                .idBod(entrada.getIdBod())
                .idProv(entrada.getIdProv())
                .build();
    }

    //Mostrar por producto
    public List<EntradaResponse> buscarPorIdProd(Long idProd) {
        log.info("Buscando entradas por producto | idProd: {}", idProd);
        return entradaRepository.findAllByIdProd(idProd)
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar por bodega
    public List<EntradaResponse> buscarPorIdBod(Long idBod) {
        log.info("Buscando entradas por bodega | idBod: {}", idBod);
        return entradaRepository.findAllByIdBod(idBod)
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar por Proveedor
    public List<EntradaResponse> buscarPorIdProv(Long idProv) {
        log.info("Buscando entradas por proveedor | idProv: {}", idProv);
        return entradaRepository.findAllByIdProv(idProv)
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }

    //Eliminar entrada
    @Transactional
    public String eliminarEntrada(Long id) {
        log.info("Eliminando entrada con id: {}", id);
        Entrada entrada = entradaRepository.findById(id).orElseThrow(() -> {
            log.warn("Entrada no encontrada con id: {}", id);
            return new RuntimeException("Entrada no encontrada");
        });
        stockClient.updateStock(UpdateStockRequest.builder()
                .idProd(entrada.getIdProd())
                .idBod(entrada.getIdBod())
                .delta(-entrada.getCantidadEntrada())
                .build());
        entradaRepository.removeByIdEntrada(id);
        log.info("Entrada eliminada y stock revertido correctamente | idEntrada: {}", id);
        return "Entrada eliminada correctamente";
    }
    private void validarExistencias(CreateEntradaRequest request) {

        if (!stockClient.buscarBodega(request.getIdBod())) {
            throw new RuntimeException(
                    "Bodega no encontrada con id: " + request.getIdBod()
            );
        }

        if (!stockClient.buscarProducto(request.getIdProd())) {
            throw new RuntimeException(
                    "Producto no encontrado con id: " + request.getIdProd()
            );
        }

        if (!stockClient.buscarProveedor(request.getIdProv())) {
            throw new RuntimeException(
                    "Proveedor no encontrado con id: " + request.getIdProv()
            );
        }
    }
}
