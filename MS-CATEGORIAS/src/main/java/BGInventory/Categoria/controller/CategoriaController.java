package BGInventory.Categoria.controller;

import BGInventory.Categoria.dto.CategoriaRequestDTO;
import BGInventory.Categoria.dto.CategoriaResponseDTO;
import BGInventory.Categoria.service.CategoriaService;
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
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Operaciones de gestión del árbol de categorías")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Value("${internal.api.key}")
    private String internalApiKey;


    //Listar todas las categorias
    @Operation(summary = "Listar todas las categorías")
    @ApiResponse(responseCode = "200", description = "Categorías obtenidas exitosamente",
            content = @Content(schema = @Schema(implementation = CategoriaResponseDTO.class)))

    @GetMapping("/obtenerCategorias")
    public ResponseEntity<CollectionModel<EntityModel<CategoriaResponseDTO>>> findAll() {
        log.info("GET /api/v1/categorias/obtenerCategorias");
        List<EntityModel<CategoriaResponseDTO>> list = categoriaService.findAll().stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(CategoriaController.class).findAll()).withSelfRel()));
    }

    // Listar Categorias padre
    @Operation(summary = "Listar categorías raíz", description = "Retorna únicamente las categorías padre")
    @GetMapping("/raices")

    public ResponseEntity<CollectionModel<EntityModel<CategoriaResponseDTO>>> findAllRaices() {
        log.info("GET /api/v1/categorias/raices");
        List<EntityModel<CategoriaResponseDTO>> list = categoriaService.obtenerRaices().stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(CategoriaController.class).findAllRaices()).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).findAll()).withRel("todas")));
    }


    // Listar categorias de un padre
    @Operation(summary = "Listar subcategorías de un padre")
    @GetMapping("/padre/{padreId}")
    public ResponseEntity<CollectionModel<EntityModel<CategoriaResponseDTO>>> findAllPadre(
            @Parameter(description = "ID de la categoría padre") @PathVariable Long padreId) {
        log.info("GET /api/v1/categorias/padre/{}", padreId);
        List<EntityModel<CategoriaResponseDTO>> list = categoriaService.obtenerPorPadre(padreId).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(CategoriaController.class).findAllPadre(padreId)).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).findById(padreId)).withRel("padre"),
                linkTo(methodOn(CategoriaController.class).findAll()).withRel("todas")));
    }


    // Buscar categoria por ID
    @Operation(summary = "Buscar categoría por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<EntityModel<CategoriaResponseDTO>> findById(
            @Parameter(description = "ID de la categoría") @PathVariable Long id) {
        log.info("GET /api/v1/categorias/buscarId/{}", id);
        return ResponseEntity.ok(toEntityModel(categoriaService.buscarPorId(id)));
    }

    // Buscar categoria por nombre
    @Operation(summary = "Buscar categorías por nombre")
    @GetMapping("/buscar")

    public ResponseEntity<CollectionModel<EntityModel<CategoriaResponseDTO>>> findByName(
            @Parameter(description = "Nombre o parte del nombre") @RequestParam String nombre) {
        log.info("GET /api/v1/categorias/buscar/{}", nombre);
        List<EntityModel<CategoriaResponseDTO>> list = categoriaService.buscarPorNombre(nombre).stream()
                .map(this::toEntityModel).toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(CategoriaController.class).findByName(nombre)).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).findAll()).withRel("todas")));
    }

    // Crear Categoría
    @Operation(summary = "Crear categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoría creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })

    @PostMapping("/crear")
    public ResponseEntity<EntityModel<CategoriaResponseDTO>> create(@Valid @RequestBody CategoriaRequestDTO dto) {
        log.info("POST /api/categorias - nombre: {}", dto.getNombre());
        return ResponseEntity.status(201).body(toEntityModel(categoriaService.save(dto)));
    }

    // Actualizar categoría
    @Operation(summary = "Actualizar categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })

    @PutMapping("/actualizarCategoria/{id}")
    public ResponseEntity<EntityModel<CategoriaResponseDTO>> update(
            @Parameter(description = "ID de la categoría") @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO dto) {
        log.info("PUT /api/v1/categorias/actualizarCategoria/{}", id);
        return ResponseEntity.ok(toEntityModel(categoriaService.actualizar(id, dto)));
    }

    // Eliminar categoría
    @Operation(summary = "Eliminar categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })

    @DeleteMapping("/eliminarCategoria/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la categoría") @PathVariable Long id) {
        log.info("DELETE /api/v1/categorias/eliminarCategoria/{}", id);
        if (!categoriaService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    // Buscar categoría por ID (Interno)
    @Operation(summary = "Buscar categoría por ID (uso interno)", hidden = true)
    @GetMapping("/interno/{id}")

    public ResponseEntity<CategoriaResponseDTO> findByInternoId(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Key") String key) {
        log.info("GET /api/v1/categorias/interno/{}", id);
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno/{}", id);
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }


    private EntityModel<CategoriaResponseDTO> toEntityModel(CategoriaResponseDTO dto) {
        EntityModel<CategoriaResponseDTO> model = EntityModel.of(dto,
                linkTo(methodOn(CategoriaController.class).findById(dto.getId())).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).update(dto.getId(), null)).withRel("actualizar"),
                linkTo(methodOn(CategoriaController.class).delete(dto.getId())).withRel("eliminar"),
                linkTo(methodOn(CategoriaController.class).findAll()).withRel("todas"));
        if (dto.getCategoriaPadreId() != null) {
            model.add(linkTo(methodOn(CategoriaController.class).findById(dto.getCategoriaPadreId())).withRel("padre"));
            model.add(linkTo(methodOn(CategoriaController.class).findAllPadre(dto.getCategoriaPadreId())).withRel("hermanas"));
        }
        return model;
    }
}
