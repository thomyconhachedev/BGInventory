package BGInventory.Proveedores.controller;

import BGInventory.Proveedores.dto.ProveedorRequestDTO;
import BGInventory.Proveedores.dto.ProveedorResponseDTO;
import BGInventory.Proveedores.service.ProveedorService;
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
@RequestMapping("/api/v1/proveedores")
@RequiredArgsConstructor
@Tag(name = "Proveedores", description = "Operaciones de gestión de proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    // Listar todos los proveedores
    @Operation(summary = "Listar todos los proveedores")
    @ApiResponse(responseCode = "200", description = "Proveedores obtenidos exitosamente",
            content = @Content(schema = @Schema(implementation = ProveedorResponseDTO.class)))

    @GetMapping("/obtenerProveedores")
    public ResponseEntity<CollectionModel<EntityModel<ProveedorResponseDTO>>> obtenerTodos() {
        log.info("GET /api/v1/proveedores/obtenerProveedores");
        List<EntityModel<ProveedorResponseDTO>> list = proveedorService.obtenerTodos().stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ProveedorController.class).obtenerTodos()).withSelfRel()));
    }

    // Buscar proveedor por ID
    @Operation(summary = "Buscar proveedor por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proveedor encontrado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado", content = @Content)
    })

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<EntityModel<ProveedorResponseDTO>> obtenerPorId(
            @Parameter(description = "ID del proveedor") @PathVariable Long id) {
        log.info("GET /api/v1/proveedores/buscarId/{}", id);
        return ResponseEntity.ok(toEntityModel(proveedorService.obtenerProveedorPorId(id)));
    }

    // Buscar proveedor por RUT
    @Operation(summary = "Buscar proveedor por RUT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proveedor encontrado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado", content = @Content)
    })

    @GetMapping("/rut/{rut}")
    public ResponseEntity<EntityModel<ProveedorResponseDTO>> obtenerPorRut(
            @Parameter(description = "RUT del proveedor") @PathVariable String rut) {
        log.info("GET /api/v1/proveedores/rut/{}", rut);
        return ResponseEntity.ok(toEntityModel(proveedorService.obtenerPorRut(rut)));
    }

    // Buscar proveedor por nombre
    @Operation(summary = "Buscar proveedores por nombre")
    @GetMapping("/buscar")

    public ResponseEntity<CollectionModel<EntityModel<ProveedorResponseDTO>>> buscarPorNombre(
            @Parameter(description = "Nombre o parte del nombre") @RequestParam String nombre) {
        log.info("GET /api/v1/proveedores/buscar?nombre={}", nombre);
        List<EntityModel<ProveedorResponseDTO>> list = proveedorService.buscarPorNombre(nombre).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ProveedorController.class).buscarPorNombre(nombre)).withSelfRel(),
                linkTo(methodOn(ProveedorController.class).obtenerTodos()).withRel("todos")));
    }

    // Crear proveedor
    @Operation(summary = "Crear proveedor")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Proveedor creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })

    @PostMapping("/crear")
    public ResponseEntity<EntityModel<ProveedorResponseDTO>> crear(@Valid @RequestBody ProveedorRequestDTO dto) {
        log.info("POST /api/v1/proveedores - nombre: {}", dto.getNombre());
        return ResponseEntity.status(201).body(toEntityModel(proveedorService.crear(dto)));
    }

    // Actualizar proveedor
    @Operation(summary = "Actualizar proveedor")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proveedor actualizado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado", content = @Content)
    })

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<EntityModel<ProveedorResponseDTO>> actualizar(
            @Parameter(description = "ID del proveedor") @PathVariable Long id,
            @Valid @RequestBody ProveedorRequestDTO dto) {
        log.info("PUT /api/v1/proveedores/actualizar/{}", id);
        return ResponseEntity.ok(toEntityModel(proveedorService.actualizar(id, dto)));
    }

    // Eliminar proveedor
    @Operation(summary = "Eliminar proveedor")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Proveedor eliminado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado", content = @Content)
    })

    @DeleteMapping("/eliminarProveedor/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del proveedor") @PathVariable Long id) {
        log.info("DELETE /api/v1/proveedores/eliminarProveedor/{}", id);
        proveedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }


    // Buscar proveedor por ID (Interno)
    @Operation(summary = "Buscar proveedor por ID (uso interno)", hidden = true)
    @GetMapping("/interno/{id}")

    public ResponseEntity<ProveedorResponseDTO> obtenerPorIdInterno(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Key") String key) {
        log.info("GET /api/v1/proveedores/interno/{}", id);
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno/{}", id);
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(proveedorService.obtenerProveedorPorId(id));
    }

    private EntityModel<ProveedorResponseDTO> toEntityModel(ProveedorResponseDTO dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(ProveedorController.class).obtenerPorId(dto.getId())).withSelfRel(),
                linkTo(methodOn(ProveedorController.class).actualizar(dto.getId(), null)).withRel("actualizar"),
                linkTo(methodOn(ProveedorController.class).eliminar(dto.getId())).withRel("eliminar"),
                linkTo(methodOn(ProveedorController.class).obtenerTodos()).withRel("todos"));
    }
}
