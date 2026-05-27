package BGInventory.Productos.controller;


import BGInventory.Productos.dto.ProductoRequestDTO;
import BGInventory.Productos.dto.ProductoResponseDTO;
import BGInventory.Productos.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    @GetMapping("/obtenerProductos")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerTodos(){
        log.info("GET /api/v1/productos/obtenerProductos");
        return  ResponseEntity.ok(productoService.obtenerTodos());
    }

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(@PathVariable Long id){
        log.info("GET /api/v1/productos/buscarId/{}", id);
        return  ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorNombre(@RequestParam String nombre){
        log.info("GET /api/v1/productos/buscar?nombre={}", nombre);

        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerPorCategoria(@PathVariable Long categoriaId){
        log.info("GET /api/v1/productos/categoria/{}", categoriaId);
        return ResponseEntity.ok(productoService.obtenerPorCategoria(categoriaId));
    }

    @GetMapping("/proveedor/{proveedorId}")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerPorProveedor(@PathVariable Long proveedorId){
        log.info("GET /api/v1/productos/proveedor/{}", proveedorId);
        return ResponseEntity.ok(productoService.obtenerPorCategoria(proveedorId));
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDTO dto){
        log.info("PUT /api/v1/productos/actualizar/{}", id);
        return ResponseEntity.ok(productoService.actualizar(dto, id));
    }

    @PostMapping("/crear")
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoRequestDTO dto){
        log.info("POST /api/v1/productos/crear - nombre: {}", dto.getNombre());
        return ResponseEntity.status(201).body(productoService.crear(dto));
    }

    @GetMapping("/interno/{id}")
    public ResponseEntity<ProductoResponseDTO> findByInternoId(@PathVariable Long id, @RequestHeader("X-Internal-Key") String key){
        log.info("GET /api/v1/categorias/interno/{}", id);
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno/{}", id);
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @DeleteMapping("/eliminarProducto/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id){
        log.info("DELETE /api/v1/productos/eliminarProducto/{}", id);
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
