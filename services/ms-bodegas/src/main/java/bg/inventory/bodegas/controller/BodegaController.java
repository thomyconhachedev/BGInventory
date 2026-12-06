package bg.inventory.bodegas.controller;

import bg.inventory.bodegas.dto.request.CreateBodegaRequest;
import bg.inventory.bodegas.dto.request.UpdateBodegaRequest;
import bg.inventory.bodegas.dto.response.BodegaResponse;
import bg.inventory.bodegas.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v1/bodegas")
@RequiredArgsConstructor
@Tag(name = "Bodegas", description = "Operaciones de gestión de bodegas y su estado")
public class BodegaController {

    private final BodegaService bodegaService;

    // Buscar bodega por ID
    @Operation(summary = "Buscar bodega por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega encontrada"),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content)
    })

    @GetMapping("/id/{id}")
    public ResponseEntity<EntityModel<BodegaResponse>> getBodegaId(
            @Parameter(description = "ID de la bodega") @PathVariable Long id) {
        return ResponseEntity.ok(toEntityModel(bodegaService.bodegaPorId(id)));
    }

    // Listar todas las bodegas
    @Operation(summary = "Listar todas las bodegas")
    @ApiResponse(responseCode = "200", description = "Bodegas obtenidas exitosamente",
            content = @Content(schema = @Schema(implementation = BodegaResponse.class)))

    @GetMapping("/allBodegas")
    public ResponseEntity<CollectionModel<EntityModel<BodegaResponse>>> getAllBodegas() {
        List<EntityModel<BodegaResponse>> list = bodegaService.listarBodegas().stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(BodegaController.class).getAllBodegas()).withSelfRel(),
                linkTo(methodOn(BodegaController.class).getAllBodegasActivas()).withRel("activas")));
    }

    // Listar bodegas activas
    @Operation(summary = "Listar bodegas activas")

    @GetMapping("/allBodegasActivas")
    public ResponseEntity<CollectionModel<EntityModel<BodegaResponse>>> getAllBodegasActivas() {
        List<EntityModel<BodegaResponse>> list = bodegaService.listarBodegasActivas().stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(BodegaController.class).getAllBodegasActivas()).withSelfRel(),
                linkTo(methodOn(BodegaController.class).getAllBodegas()).withRel("todas")));
    }

    // Buscar bodega por nombre
    @Operation(summary = "Buscar bodega por nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega encontrada"),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content)
    })

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<EntityModel<BodegaResponse>> getBodegaByName(
            @Parameter(description = "Nombre de la bodega") @PathVariable String nombre) {
        return ResponseEntity.ok(toEntityModel(bodegaService.bodegaPorNombre(nombre)));
    }

    // Crear bodega
    @Operation(summary = "Crear bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bodega creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Ya existe una bodega con ese nombre", content = @Content)
    })

    @PostMapping("/crearBodega")
    public ResponseEntity<EntityModel<BodegaResponse>> createBodega(
            @RequestBody @Valid CreateBodegaRequest request) {
        EntityModel<BodegaResponse> model = toEntityModel(bodegaService.crearBodega(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }

    // Activar bodega
    @Operation(summary = "Activar bodega", description = "Reactiva una bodega previamente desactivada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega activada"),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content)
    })

    @PostMapping("/activar/{id}")
    public ResponseEntity<EntityModel<String>> activateBodega(
            @Parameter(description = "ID de la bodega") @PathVariable Long id) {
        String mensaje = bodegaService.activarBodega(id);
        EntityModel<String> model = EntityModel.of(mensaje,
                linkTo(methodOn(BodegaController.class).getBodegaId(id)).withRel("bodega"),
                linkTo(methodOn(BodegaController.class).getAllBodegasActivas()).withRel("activas"));
        return ResponseEntity.ok(model);
    }

    // Actualizar bodega
    @Operation(summary = "Actualizar bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega actualizada"),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content)
    })

    @PatchMapping("/actualizar/{id}")
    public ResponseEntity<EntityModel<BodegaResponse>> updateBodega(
            @Parameter(description = "ID de la bodega") @PathVariable Long id,
            @RequestBody @Valid UpdateBodegaRequest request) {
        return ResponseEntity.ok(toEntityModel(bodegaService.actualizarBodega(id, request)));
    }

    // Desactivar bodega
    @Operation(summary = "Desactivar bodega", description = "Realiza un borrado lógico de la bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega desactivada"),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content)
    })

    @DeleteMapping("/desactivar/{id}")
    public ResponseEntity<EntityModel<String>> deleteBodega(
            @Parameter(description = "ID de la bodega") @PathVariable Long id) {
        String mensaje = bodegaService.desactivarBodega(id);
        EntityModel<String> model = EntityModel.of(mensaje,
                linkTo(methodOn(BodegaController.class).activateBodega(id)).withRel("activar"),
                linkTo(methodOn(BodegaController.class).getAllBodegas()).withRel("todas"));
        return ResponseEntity.ok(model);
    }

    private EntityModel<BodegaResponse> toEntityModel(BodegaResponse dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(BodegaController.class).getBodegaId(dto.getIdBod())).withSelfRel(),
                linkTo(methodOn(BodegaController.class).updateBodega(dto.getIdBod(), null)).withRel("actualizar"),
                linkTo(methodOn(BodegaController.class).deleteBodega(dto.getIdBod())).withRel("desactivar"),
                linkTo(methodOn(BodegaController.class).activateBodega(dto.getIdBod())).withRel("activar"),
                linkTo(methodOn(BodegaController.class).getAllBodegas()).withRel("todas"));
    }
}