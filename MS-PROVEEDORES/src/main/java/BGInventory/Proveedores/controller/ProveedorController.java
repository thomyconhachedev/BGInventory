package BGInventory.Proveedores.controller;


import BGInventory.Proveedores.dto.ProveedorRequestDTO;
import BGInventory.Proveedores.dto.ProveedorResponseDTO;
import BGInventory.Proveedores.service.ProveedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    @GetMapping("/obtenerProveedores")
    public ResponseEntity<List<ProveedorResponseDTO>> obtenerTodos(){
        log.info("GET /api/v1/proveedores/obtenerProveedores");
        return ResponseEntity.ok(proveedorService.obtenerTodos());
    }

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<ProveedorResponseDTO> obtenerPorId(@PathVariable Long id){
        log.info("GET /api/v1/proveedores/buscarId/{}", id);
        return ResponseEntity.ok(proveedorService.obtenerProveedorPorId(id));
    }

    @GetMapping("/rut/{rut}")
    public  ResponseEntity<ProveedorResponseDTO> obtenerPorRut(@PathVariable String rut){
        log.info("GET /api/v1/proveedores/rut/{}", rut);
        return ResponseEntity.ok(proveedorService.obtenerPorRut(rut));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProveedorResponseDTO>> buscarPorNombre(@RequestParam String nombre){
        log.info("GET /api/v1/proveedores/buscar?nombre{}", nombre);
        return ResponseEntity.ok(proveedorService.buscarPorNombre(nombre));
    }

    @GetMapping("/interno/{id}")
    public ResponseEntity<ProveedorResponseDTO> obtenerPorIdInterno(@PathVariable Long id, @RequestHeader("X-Internal-Key") String key) {
        log.info("GET /api/v1/proveedores/interno/{}", id);
        if (!key.equals(internalApiKey)) {
            log.error("X-Internal-Key inválida en GET /interno/{}", id);
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(proveedorService.obtenerProveedorPorId(id));
    }

    @PostMapping("/crear")
    public ResponseEntity<ProveedorResponseDTO> crear(@Valid @RequestBody ProveedorRequestDTO dto){
        log.info("POST /api/v1/proveedores - nombre: {}", dto.getNombre());
        return ResponseEntity.status(201).body(proveedorService.crear(dto));
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<ProveedorResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorRequestDTO dto){
        log.info("PUT /api/v1/proveedores/actualizar/{}", id);
        return ResponseEntity.ok(proveedorService.actualizar(id,dto));
    }

    @DeleteMapping("/eliminarProveedor/{id}")
    public ResponseEntity<ProveedorResponseDTO> eliminar(@PathVariable Long id){
        log.info("DELETE /api/v1/proveedores/eliminarProveedor/{}", id);
        proveedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
