package BGInventory.Productos.controller;


import BGInventory.Productos.dto.ProductoRequestDTO;
import BGInventory.Productos.dto.ProductoResponseDTO;
import BGInventory.Productos.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<ProductoResponseDTO>> obtenerTodos(){
        log.info("GET /api/productos");
        return  ResponseEntity.ok(productoService.obtenerTodos());
    }


    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(@PathVariable Long id){
        log.info("GET /api/productos/{}", id);
        return  ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorNombre(@RequestParam String nombre){
        log.info("GET /api/productos/buscar?nombre={}", nombre);

        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerPorCategoria(@PathVariable Long categoriaId){
        log.info("GET /api/productos/categoria/{}", categoriaId);
        return ResponseEntity.ok(productoService.obtenerPorCategoria(categoriaId));
    }

    @GetMapping("/proveedor/{proveedorId}")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerPorProveedor(@PathVariable Long proveedorId){
        log.info("GET /api/productos/proveedor/{}", proveedorId);
        return ResponseEntity.ok(productoService.obtenerPorCategoria(proveedorId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDTO dto){
        log.info("PUT /api/productos/{}", id);
        return ResponseEntity.ok(productoService.actualizar(dto, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id){
        log.info("DELETE /api/productos/{}", id);
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
