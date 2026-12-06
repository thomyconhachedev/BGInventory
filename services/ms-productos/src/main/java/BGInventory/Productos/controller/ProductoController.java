package BGInventory.Productos.controller;


import BGInventory.Productos.dto.ProductoRequestDTO;
import BGInventory.Productos.dto.ProductoResponseDTO;
import BGInventory.Productos.service.ProductoService;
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

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Slf4j
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Operaciones sobre el catálogo de productos")
public class ProductoController {

    private final ProductoService productoService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    // Listar todos los productos
    @Operation(summary = "Listar todos los productos", description = "Retorna todos los productos registrados en el sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente",
                    content = @Content(schema = @Schema(implementation = ProductoResponseDTO.class)))
    })

    @GetMapping("/obtenerProductos")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> obtenerTodos() {
        log.info("GET /api/v1/productos/obtenerProductos");
        List<EntityModel<ProductoResponseDTO>> productos = productoService.obtenerTodos().stream()
                .map(this::toEntityModel)
                .toList();

        CollectionModel<EntityModel<ProductoResponseDTO>> collection = CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).obtenerTodos()).withSelfRel());

        return ResponseEntity.ok(collection);
    }


    // Buscar por ID
    @Operation(summary = "Buscar producto por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<EntityModel<ProductoResponseDTO>> obtenerPorId(
            @Parameter(description = "ID del producto") @PathVariable Long id) {
        log.info("GET /api/v1/productos/buscarId/{}", id);
        return ResponseEntity.ok(toEntityModel(productoService.obtenerPorId(id)));
    }


    //Buscar por Nombre
    @Operation(summary = "Buscar productos por nombre")
    @GetMapping("/buscar")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> buscarPorNombre(
            @Parameter(description = "Nombre o parte del nombre") @RequestParam String nombre) {
        log.info("GET /api/v1/productos/buscar?nombre={}", nombre);
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorNombre(nombre).stream()
                .map(this::toEntityModel)
                .toList();
        CollectionModel<EntityModel<ProductoResponseDTO>> collection = CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).buscarPorNombre(nombre)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerTodos()).withRel("todos"));
        return ResponseEntity.ok(collection);
    }



    // Buscar por Categoría
    @Operation(summary = "Obtener productos por categoría")
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> obtenerPorCategoria(
            @Parameter(description = "ID de la categoría") @PathVariable Long categoriaId) {
        log.info("GET /api/v1/productos/categoria/{}", categoriaId);
        List<EntityModel<ProductoResponseDTO>> productos = productoService.obtenerPorCategoria(categoriaId).stream()
                .map(this::toEntityModel)
                .toList();
        CollectionModel<EntityModel<ProductoResponseDTO>> collection = CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).obtenerPorCategoria(categoriaId)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerTodos()).withRel("todos"));
        return ResponseEntity.ok(collection);
    }


    //Buscar por proveedor
    @Operation(summary = "Obtener productos por proveedor")
    @GetMapping("/proveedor/{proveedorId}")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> obtenerPorProveedor(
            @Parameter(description = "ID del proveedor") @PathVariable Long proveedorId) {
        log.info("GET /api/v1/productos/proveedor/{}", proveedorId);
        List<EntityModel<ProductoResponseDTO>> productos = productoService.obtenerPorProveedor(proveedorId).stream()
                .map(this::toEntityModel)
                .toList();
        CollectionModel<EntityModel<ProductoResponseDTO>> collection = CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).obtenerPorProveedor(proveedorId)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerTodos()).withRel("todos"));
        return ResponseEntity.ok(collection);
    }


    // Actualizar producto
    @Operation(summary = "Actualizar producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<EntityModel<ProductoResponseDTO>> actualizar(
            @Parameter(description = "ID del producto") @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDTO dto) {
        log.info("PUT /api/v1/productos/actualizar/{}", id);
        return ResponseEntity.ok(toEntityModel(productoService.actualizar(dto, id)));
    }


    // Crear producto
    @Operation(summary = "Crear producto")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    })
    @PostMapping("/crear")
    public ResponseEntity<EntityModel<ProductoResponseDTO>> crear(@Valid @RequestBody ProductoRequestDTO dto) {
        log.info("POST /api/v1/productos/crear - nombre: {}", dto.getNombre());
        EntityModel<ProductoResponseDTO> model = toEntityModel(productoService.crear(dto));
        return ResponseEntity.status(201).body(model);
    }


    // Eliminar producto
    @Operation(summary = "Eliminar producto", description = "Elimina un producto por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })

    @DeleteMapping("/eliminarProducto/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del producto") @PathVariable Long id) {
        log.info("DELETE /api/v1/productos/eliminarProducto/{}", id);
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }


    // Buscar producto por ID interno
    @Operation(summary = "Buscar producto por ID (uso interno)", hidden = true)
    @GetMapping("/interno/{id}")
    public ResponseEntity<ProductoResponseDTO> findByInternoId(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Key") String key) {
        log.info("GET /api/v1/productos/interno/{}", id);
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno/{}", id);
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }


    private EntityModel<ProductoResponseDTO> toEntityModel(ProductoResponseDTO dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(ProductoController.class).obtenerPorId(dto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).actualizar(dto.getId(), null)).withRel("actualizar"),
                linkTo(methodOn(ProductoController.class).eliminar(dto.getId())).withRel("eliminar"),
                linkTo(methodOn(ProductoController.class).obtenerTodos()).withRel("todos"));
    }

}
