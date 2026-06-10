package BGInventory.Transferencia.controller;

import BGInventory.Transferencia.dto.TransferenciaRequestDTO;
import BGInventory.Transferencia.dto.TransferenciaResponseDTO;
import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.service.TransferenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/transferencias")
@RequiredArgsConstructor
@Tag(name = "Transferencias", description = "Operaciones de gestión de transferencias de stock entre bodegas")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    // Listar transferencias
    @Operation(summary = "Listar todas las transferencias")
    @ApiResponse(responseCode = "200", description = "Transferencias obtenidas exitosamente",
            content = @Content(schema = @Schema(implementation = TransferenciaResponseDTO.class)))

    @GetMapping("/obtenerTransferencias")
    public ResponseEntity<CollectionModel<EntityModel<TransferenciaResponseDTO>>> obtenerTodas() {
        log.info("GET /api/v1/transferencias/obtenerTransferencias");
        List<EntityModel<TransferenciaResponseDTO>> list = transferenciaService.obtenerTodas().stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(TransferenciaController.class).obtenerTodas()).withSelfRel()));
    }

    // Buscar transferencia por ID
    @Operation(summary = "Buscar transferencia por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transferencia encontrada"),
            @ApiResponse(responseCode = "404", description = "Transferencia no encontrada", content = @Content)
    })

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<EntityModel<TransferenciaResponseDTO>> obtenerPorId(
            @Parameter(description = "ID de la transferencia") @PathVariable Long id) {
        log.info("GET /api/v1/transferencias/buscarId/{}", id);
        return ResponseEntity.ok(toEntityModel(transferenciaService.obtenerPorId(id)));
    }

    // Listar transferencias por estado
    @Operation(summary = "Listar transferencias por estado",
            description = "Estados posibles: PENDIENTE, COMPLETADA, CANCELADA")

    @GetMapping("/estado/{estado}")
    public ResponseEntity<CollectionModel<EntityModel<TransferenciaResponseDTO>>> obtenerPorEstado(
            @Parameter(description = "Estado de la transferencia") @PathVariable EstadoTransferencia estado) {
        log.info("GET /api/v1/transferencias/estado/{}", estado);
        List<EntityModel<TransferenciaResponseDTO>> list = transferenciaService.obtenerPorEstado(estado).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(TransferenciaController.class).obtenerPorEstado(estado)).withSelfRel(),
                linkTo(methodOn(TransferenciaController.class).obtenerTodas()).withRel("todas")));
    }

    // Listar transferencias de un producto
    @Operation(summary = "Listar transferencias de un producto")

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<CollectionModel<EntityModel<TransferenciaResponseDTO>>> obtenerPorProducto(
            @Parameter(description = "ID del producto") @PathVariable Long productoId) {
        log.info("GET /api/v1/transferencias/producto/{}", productoId);
        List<EntityModel<TransferenciaResponseDTO>> list = transferenciaService.obtenerPorProducto(productoId).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(TransferenciaController.class).obtenerPorProducto(productoId)).withSelfRel(),
                linkTo(methodOn(TransferenciaController.class).obtenerTodas()).withRel("todas")));
    }

    // Listar transferencias por bodega origen
    @Operation(summary = "Listar transferencias por bodega de origen")

    @GetMapping("/bodega-origen/{bodegaId}")
    public ResponseEntity<CollectionModel<EntityModel<TransferenciaResponseDTO>>> obtenerPorBodegaOrigen(
            @Parameter(description = "ID de la bodega origen") @PathVariable Long bodegaId) {
        log.info("GET /api/v1/transferencias/bodega-origen/{}", bodegaId);
        List<EntityModel<TransferenciaResponseDTO>> list = transferenciaService.obtenerPorBodegaOrigen(bodegaId).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(TransferenciaController.class).obtenerPorBodegaOrigen(bodegaId)).withSelfRel(),
                linkTo(methodOn(TransferenciaController.class).obtenerTodas()).withRel("todas")));
    }

    // Listar transferencias por bodega destino
    @Operation(summary = "Listar transferencias por bodega de destino")

    @GetMapping("/bodega-destino/{bodegaId}")
    public ResponseEntity<CollectionModel<EntityModel<TransferenciaResponseDTO>>> obtenerPorBodegaDestino(
            @Parameter(description = "ID de la bodega destino") @PathVariable Long bodegaId) {
        log.info("GET /api/v1/transferencias/bodega-destino/{}", bodegaId);
        List<EntityModel<TransferenciaResponseDTO>> list = transferenciaService.obtenerPorBodegaDestino(bodegaId).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(TransferenciaController.class).obtenerPorBodegaDestino(bodegaId)).withSelfRel(),
                linkTo(methodOn(TransferenciaController.class).obtenerTodas()).withRel("todas")));
    }

    // Crear transferencia
    @Operation(summary = "Crear transferencia")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transferencia creada en estado PENDIENTE"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content)
    })

    @PostMapping("/crear")
    public ResponseEntity<EntityModel<TransferenciaResponseDTO>> crear(
            @Valid @RequestBody TransferenciaRequestDTO dto) {
        log.info("POST /api/v1/transferencias/crear - producto: {}, origen: {}, destino: {}",
                dto.getProductoId(), dto.getBodegaOrigenId(), dto.getBodegaDestinoId());
        return ResponseEntity.status(201).body(toEntityModel(transferenciaService.crear(dto)));
    }

    // Completar transferencia
    @Operation(summary = "Completar transferencia", description = "Marca la transferencia como COMPLETADA")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transferencia completada"),
            @ApiResponse(responseCode = "404", description = "Transferencia no encontrada", content = @Content)
    })

    @PatchMapping("/cambiarEstado/{id}/completar")
    public ResponseEntity<EntityModel<TransferenciaResponseDTO>> completar(
            @Parameter(description = "ID de la transferencia") @PathVariable Long id) {
        log.info("PATCH /api/v1/transferencias/cambiarEstado/{}/completar", id);
        return ResponseEntity.ok(toEntityModel(transferenciaService.completar(id)));
    }

    // Cancelar transferencia
    @Operation(summary = "Cancelar transferencia", description = "Marca la transferencia como CANCELADA")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transferencia cancelada"),
            @ApiResponse(responseCode = "404", description = "Transferencia no encontrada", content = @Content)
    })

    @PatchMapping("/cambiarEstado/{id}/cancelar")
    public ResponseEntity<EntityModel<TransferenciaResponseDTO>> cancelar(
            @Parameter(description = "ID de la transferencia") @PathVariable Long id) {
        log.info("PATCH /api/v1/transferencias/cambiarEstado/{}/cancelar", id);
        return ResponseEntity.ok(toEntityModel(transferenciaService.cancelar(id)));
    }

    // Obtener transferencias (Interno)
    @Operation(summary = "Obtener todas las transferencias (uso interno)", hidden = true)

    @GetMapping("/interno")
    public ResponseEntity<List<TransferenciaResponseDTO>> obtenerTodasInterno(
            @RequestHeader("X-Internal-Key") String key) {
        log.info("GET /api/v1/transferencias/interno");
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key invalida en GET /interno");
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(transferenciaService.obtenerTodas());
    }

    private EntityModel<TransferenciaResponseDTO> toEntityModel(TransferenciaResponseDTO dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(TransferenciaController.class).obtenerPorId(dto.getId())).withSelfRel(),
                linkTo(methodOn(TransferenciaController.class).obtenerTodas()).withRel("todas"),
                linkTo(methodOn(TransferenciaController.class).completar(dto.getId())).withRel("completar"),
                linkTo(methodOn(TransferenciaController.class).cancelar(dto.getId())).withRel("cancelar"));
    }
}