package BGInventory.Categoria.controller;

import BGInventory.Categoria.dto.CategoriaRequestDTO;
import BGInventory.Categoria.dto.CategoriaResponseDTO;
import BGInventory.Categoria.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    @GetMapping("/obtenerCategorias")
    public ResponseEntity<List<CategoriaResponseDTO>> findAll(){
        log.info("GET /api/v1/categorias/obtenerCategorias");
        return ResponseEntity.ok().body(categoriaService.findAll());
    }

    @GetMapping("/raices")
    public ResponseEntity<List<CategoriaResponseDTO>> findAllRaices(){
        log.info("GET /api/v1/categorias/raices");
        return ResponseEntity.ok(categoriaService.obtenerRaices());
    }

    @GetMapping("/padre/{padreId}")
    public ResponseEntity<List<CategoriaResponseDTO>> findAllPadre(@PathVariable Long padreId){
        log.info("GET /api/v1/categorias/padre/{}", padreId);
        return ResponseEntity.ok(categoriaService.obtenerPorPadre(padreId));
    }

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<CategoriaResponseDTO> findById(@PathVariable Long id){
        log.info("GET /api/v1/categorias/buscarId/{}", id);
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    @GetMapping("/interno/{id}")
    public ResponseEntity<CategoriaResponseDTO> findByInternoId(@PathVariable Long id, @RequestHeader("X-Internal-Key") String key){
        log.info("GET /api/v1/categorias/interno/{}", id);
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno/{}", id);
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<CategoriaResponseDTO>> findByName(@RequestParam String nombre){
        log.info("GET /api/v1/categorias/buscar/{}", nombre);
        return ResponseEntity.ok(categoriaService.buscarPorNombre(nombre));
    }

    @PostMapping("/crear")
    public ResponseEntity<CategoriaResponseDTO> create(@Valid @RequestBody CategoriaRequestDTO dto){
        log.info("POST /api/categorias - nombre: {}", dto.getNombre());
        return ResponseEntity.status(201).body(categoriaService.save(dto));
    }

    @PutMapping("/actualizarCategoria/{id}")
    public ResponseEntity<CategoriaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody CategoriaRequestDTO dto){
        log.info("PUT /api/v1/categorias/actualizarCategoria/{}", id);
        return ResponseEntity.ok(categoriaService.actualizar(id, dto));
    }

    @DeleteMapping("/eliminarCategoria/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        log.info("DELETE /api/v1/categorias/eliminarCategoria/{}", id);
        if (!categoriaService.eliminar(id)){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

}
