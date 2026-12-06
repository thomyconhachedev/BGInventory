package BGInventory.Transferencia.service;


import BGInventory.Transferencia.dto.ProductoExternoDTO;
import BGInventory.Transferencia.dto.TransferenciaRequestDTO;
import BGInventory.Transferencia.dto.TransferenciaResponseDTO;
import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.model.Transferencia;
import BGInventory.Transferencia.repository.TransferenciaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferenciaService {

    private final TransferenciaRepository transferenciaRepository;
    private final WebClient webClient;


    @Value("${ms.productos.url}")
    private String msProductosUrl;

    @Value("${ms.bodegas.url}")
    private String msBodegasURL;

    @Value("${internal.api.key}")
    private String internalApiKey;


    private TransferenciaResponseDTO mapToDTO(Transferencia transferencia){
        return new TransferenciaResponseDTO(
          transferencia.getId(),
          transferencia.getProductoId(),
          null,
          transferencia.getBodegaOrigenId(),
          transferencia.getBodegaDestinoId(),
          transferencia.getCantidad(),
          transferencia.getEstado(),
          transferencia.getObservacion(),
          transferencia.getFechaCreacion(),
          transferencia.getFechaActualizacion()
        );
    }

    private TransferenciaResponseDTO mapToDTOWName(Transferencia t, String productoNombre){
        return new TransferenciaResponseDTO(
                t.getId(),
                t.getProductoId(),
                productoNombre,
                t.getBodegaOrigenId(),
                t.getBodegaDestinoId(),
                t.getCantidad(),
                t.getEstado(),
                t.getObservacion(),
                t.getFechaCreacion(),
                t.getFechaActualizacion()
        );
    }

    private ProductoExternoDTO obtenerProducto(Long productoId) {
        log.info("Consultando ms-productos para validar productoId={}", productoId);
        try {
            return webClient.get()
                    .uri(msProductosUrl + "/api/v1/productos/interno/" + productoId)
                    .header("X-Internal-Key", internalApiKey)
                    .retrieve()
                    .bodyToMono(ProductoExternoDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Producto no encontrado en ms-productos con id={}", productoId);
            throw new RuntimeException("Producto no encontrado con id: " + productoId);
        } catch (Exception e) {
            log.error("Error al conectar con ms-productos: {}", e.getMessage());
            throw new RuntimeException("No se pudo conectar con ms-productos. Intente más tarde.");
        }
    }


    private void validarBodegaExiste(Long bodegaId, String tipo){
        try{
            webClient.get()
                    .uri(msBodegasURL + "/api/v1/bodegas/id/{bodegaId}", bodegaId)
                    .header("X-Internal-Key", internalApiKey)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
            log.info("Bodega {} id={} validada correctamente", tipo, bodegaId);
        } catch (Exception e){
            log.error("No se pudo validar la bodega {} id={}: {}", tipo, bodegaId, e.getMessage());
            throw new RuntimeException("No se encontró la bodega " + tipo + " con id: " + bodegaId);
        }
    }


    public List<TransferenciaResponseDTO> obtenerTodas() {
        log.info("Listando todas las transferencias");
        return transferenciaRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public TransferenciaResponseDTO obtenerPorId(Long id){
        log.info("Buscando transferencia con id={}", id);
        Transferencia transferencia = transferenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transferencia no encontrada con id: " + id));
        return mapToDTO(transferencia);
    }

    public List<TransferenciaResponseDTO> obtenerPorEstado(EstadoTransferencia estado){
        log.info("Listando transferencias con estado={}", estado);
        return transferenciaRepository.findByEstado(estado)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<TransferenciaResponseDTO> obtenerPorProducto(Long productoId){
        log.info("Listando transferencias del producto id={}", productoId);
        return transferenciaRepository.findByProductoId(productoId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<TransferenciaResponseDTO> obtenerPorBodegaOrigen(Long bodegaId){
        log.info("Listando transferencia de bodega destino id={}", bodegaId);
        return transferenciaRepository.findByBodegaOrigenId(bodegaId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<TransferenciaResponseDTO> obtenerPorBodegaDestino(Long bodegaId){
        log.info("Listando transfrencias de bodega destino id={}", bodegaId);
        return transferenciaRepository.findByBodegaDestinoId(bodegaId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public TransferenciaResponseDTO crear(TransferenciaRequestDTO dto) {
        log.info("Creando transferencia de bodega {} a bodega {}", dto.getBodegaOrigenId(), dto.getBodegaDestinoId());

        if (dto.getBodegaOrigenId().equals(dto.getBodegaDestinoId())) {
            throw new RuntimeException("La bodega origen y destino no pueden ser la misma");
        }

        ProductoExternoDTO producto = obtenerProducto(dto.getProductoId());

        validarBodegaExiste(dto.getBodegaOrigenId(), "origen");
        validarBodegaExiste(dto.getBodegaDestinoId(), "destino");

        Transferencia transferencia = new Transferencia();
        transferencia.setProductoId(dto.getProductoId());
        transferencia.setBodegaOrigenId(dto.getBodegaOrigenId());
        transferencia.setBodegaDestinoId(dto.getBodegaDestinoId());
        transferencia.setCantidad(dto.getCantidad());
        transferencia.setObservacion(dto.getObservacion());
        transferencia.setEstado(EstadoTransferencia.PENDIENTE);

        Transferencia guardada = transferenciaRepository.save(transferencia);
        log.info("Transferencia creada con id={} en estado PENDIENTE", guardada.getId());
        return mapToDTOWName(guardada, producto.getNombre());
    }

    public TransferenciaResponseDTO completar(Long id){
        log.info("Completando transferencia id={}", id);
        Transferencia transferencia = transferenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transferencia no encontrada con id: " + id));

        if (transferencia.getEstado() != EstadoTransferencia.PENDIENTE) {
            throw new RuntimeException("Solo se pueden completar transferencias en estado PENDIENTE. Estado actual: " + transferencia.getEstado());
        }

        transferencia.setEstado(EstadoTransferencia.COMPLETADA);
        log.info("Transferencia id={} marcada como COMPLETADA", id);
        return mapToDTO(transferenciaRepository.save(transferencia));
    }

    public TransferenciaResponseDTO cancelar(Long id){
        log.info("Transferencia cancelada con id={}", id);
        Transferencia transferencia = transferenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transferencia no encontrada con id: " + id));

        if (transferencia.getEstado() == EstadoTransferencia.CANCELADA){
            throw new RuntimeException("La transferencia ya está cancelada");
        }

        transferencia.setEstado(EstadoTransferencia.CANCELADA);
        log.info("Transferencia id={} marcada como CANCELADA", id);
        return mapToDTO(transferenciaRepository.save(transferencia));
    }
}
