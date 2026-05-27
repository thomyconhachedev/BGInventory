package BGInventory.Transferencia.controller;


import BGInventory.Transferencia.dto.TransferenciaRequestDTO;
import BGInventory.Transferencia.dto.TransferenciaResponseDTO;
import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.service.TransferenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/transferencias")
@RequiredArgsConstructor
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    @GetMapping("/obtenerTransferencias")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerTodas() {
        log.info("GET /api/v1/transferencias/obtenerTransferencias");
        return ResponseEntity.ok(transferenciaService.obtenerTodas());
    }

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<TransferenciaResponseDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /api/v1/transferencias/buscarId/{}", id);
        return ResponseEntity.ok(transferenciaService.obtenerPorId(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerPorEstado(@PathVariable EstadoTransferencia estado) {
        log.info("GET /api/v1/transferencias/estado/{}", estado);
        return ResponseEntity.ok(transferenciaService.obtenerPorEstado(estado));
    }

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerPorProducto(@PathVariable Long productoId) {
        log.info("GET /api/v1/transferencias/producto/{}", productoId);
        return ResponseEntity.ok(transferenciaService.obtenerPorProducto(productoId));
    }

    @GetMapping("/bodega-origen/{bodegaId}")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerPorBodegaOrigen(@PathVariable Long bodegaId) {
        log.info("GET /api/v1/transferencias/bodega-origen/{}", bodegaId);
        return ResponseEntity.ok(transferenciaService.obtenerPorBodegaOrigen(bodegaId));
    }

    @GetMapping("/bodega-destino/{bodegaId}")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerPorBodegaDestino(@PathVariable Long bodegaId) {
        log.info("GET /api/v1/transferencias/bodega-destino/{}", bodegaId);
        return ResponseEntity.ok(transferenciaService.obtenerPorBodegaDestino(bodegaId));
    }

    @PostMapping("/crear")
    public ResponseEntity<TransferenciaResponseDTO> crear (@Valid @RequestBody TransferenciaRequestDTO dto) {
        log.info("POST /api/v1/transferencias/crear - producto: {}, origen: {}, destino: {}", dto.getProductoId(), dto.getBodegaOrigenId(), dto.getBodegaDestinoId());
        return ResponseEntity.status(201).body(transferenciaService.crear(dto));
    }

    @GetMapping("/interno")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerTodasInterno(
            @RequestHeader("X-Internal-Key") String key) {
        log.info("GET /api/v1/transferencias/interno");
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno");
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(transferenciaService.obtenerTodas());
    }

    @PatchMapping("/cambiarEstado/{id}/completar")
    public ResponseEntity<TransferenciaResponseDTO> completar(@PathVariable Long id){
        log.info("PATCH /api/v1/transferencias/cambiarEstado/{}/completar", id);
        return ResponseEntity.ok(transferenciaService.completar(id));
    }

    @PatchMapping("/cambiarEstado/{id}/cancelar")
    public ResponseEntity<TransferenciaResponseDTO> cancelar(@PathVariable Long id){
        log.info("Patch /api/v1/transferencias/cambiarEstado/{}/cancelar", id);
        return ResponseEntity.ok(transferenciaService.cancelar(id));
    }
}
