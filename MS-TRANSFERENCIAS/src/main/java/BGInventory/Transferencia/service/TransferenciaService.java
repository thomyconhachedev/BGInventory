package BGInventory.Transferencia.service;


import BGInventory.Transferencia.dto.TransferenciaRequestDTO;
import BGInventory.Transferencia.dto.TransferenciaResponseDTO;
import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.model.Transferencia;
import BGInventory.Transferencia.repository.TransferenciaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferenciaService {

    private final TransferenciaRepository transferenciaRepository;
    private final WebClient webClient;

    private TransferenciaResponseDTO mapToDTO(Transferencia transferencia){
        return new TransferenciaResponseDTO(
          transferencia.getId(),
          transferencia.getProductoId(),
          transferencia.getBodegaOrigenId(),
          transferencia.getBodegaDestinoId(),
          transferencia.getCantidad(),
          transferencia.getEstado(),
          transferencia.getObservacion(),
          transferencia.getFechaCreacion(),
          transferencia.getFechaActualizacion()
        );
    }

    private void validarProductoExistente(Long productoId){
        try{
            webClient.get()
                    .uri("http://localhost:8086/api/productos/{id}", productoId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
            log.info("Producto id={} validado correctamente", productoId);
        } catch (Exception e){
            log.error("No se pudo validar el producto id={}: {}", productoId, e.getMessage());
            throw new RuntimeException("No se encontró el producto con id: " + productoId);
        }
    }

    private void validarBodegaExiste(Long bodegaId, String tipo){
        try{
            webClient.get()
                    .uri("http://localhost:8086/api/bodegas/{id}", bodegaId)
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
        log.info("Listadno transferencias con estado={}", estado);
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
        log.info("Listando trasferencia de bodega destino id={}", bodegaId);
        return transferenciaRepository.findByBodegaDestinoId(bodegaId)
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

        validarProductoExistente(dto.getProductoId());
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
        return mapToDTO(guardada);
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
        log.info("Cancelada transferencia id={}", id);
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
