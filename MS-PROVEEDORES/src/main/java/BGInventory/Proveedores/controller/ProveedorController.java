package BGInventory.Proveedores.controller;


import BGInventory.Proveedores.dto.ProveedorRequestDTO;
import BGInventory.Proveedores.dto.ProveedorResponseDTO;
import BGInventory.Proveedores.service.ProveedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @GetMapping
    public ResponseEntity<List<ProveedorResponseDTO>> obtenerTodos(){
        log.info("GET /api/proveedores");
        return ResponseEntity.ok(proveedorService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorResponseDTO> obtenerPorId(@PathVariable Long id){
        log.info("GET /api/proveedores/{}", id);
        return ResponseEntity.ok(proveedorService.obtenerProveedorPorId(id));
    }

    @GetMapping("/rut/{rut}")
    public  ResponseEntity<ProveedorResponseDTO> obtenerPorRut(@PathVariable String rut){
        log.info("GET /api/proveedores/rut/{}", rut);
        return ResponseEntity.ok(proveedorService.obtenerPorRut(rut));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProveedorResponseDTO>> buscarPorNombre(@RequestParam String nombre){
        log.info("GET /api/proveedores/buscar?nombre{}", nombre);
        return ResponseEntity.ok(proveedorService.buscarPorNombre(nombre));
    }

    @PostMapping
    public ResponseEntity<ProveedorResponseDTO> crear(@Valid @RequestBody ProveedorRequestDTO dto){
        log.info("POST /api/proveedores - nombre: {}", dto.getNombre());
        return ResponseEntity.status(201).body(proveedorService.crear(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProveedorResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorRequestDTO dto){
        log.info("PUT /api/proveedores/{}", id);
        return ResponseEntity.ok(proveedorService.actualizar(id,dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ProveedorResponseDTO> eliminar(@PathVariable Long id){
        log.info("DELETE /api/proveedores/{}", id);
        proveedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
