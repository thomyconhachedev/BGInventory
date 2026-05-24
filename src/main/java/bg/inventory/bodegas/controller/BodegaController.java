package bg.inventory.bodegas.controller;

import bg.inventory.bodegas.dto.request.CreateBodegaRequest;
import bg.inventory.bodegas.dto.request.UpdateBodegaRequest;
import bg.inventory.bodegas.dto.response.BodegaResponse;
import bg.inventory.bodegas.service.BodegaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bodegas")
@RequiredArgsConstructor
public class BodegaController {

    private final BodegaService bodegaService;

    //Get Mapping's
    @GetMapping("/id/{id}")
    public ResponseEntity<BodegaResponse> getBodegaId(@PathVariable Long id){
        return ResponseEntity.ok(bodegaService.bodegaPorId(id));
    }
    @GetMapping("/allBodegas")
    public ResponseEntity<List<BodegaResponse>> getAllBodegas(){
        return ResponseEntity.ok(bodegaService.listarBodegas());
    }
    @GetMapping("/allBodegasActivas")
    public ResponseEntity<List<BodegaResponse>> getAllBodegasActivas(){
        return ResponseEntity.ok(bodegaService.listarBodegasActivas());
    }
    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<BodegaResponse> getBodegaByName(@PathVariable String nombre){
        return ResponseEntity.ok(bodegaService.bodegaPorNombre(nombre));
    }
    //Post Mapping
    @PostMapping("/crearBodega")
    public ResponseEntity<BodegaResponse> createBodega(@RequestBody @Valid CreateBodegaRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.crearBodega(request));
    }
    @PostMapping("/activar/{id}")
    public ResponseEntity<String> activateBodega(@PathVariable Long id){
        return ResponseEntity.ok(bodegaService.activarBodega(id));
    }
    //Patch Mapping
    @PatchMapping("/actualizar/{id}")
    public ResponseEntity<BodegaResponse> updateBodega(@PathVariable Long id, @RequestBody @Valid UpdateBodegaRequest request){
        return ResponseEntity.ok(bodegaService.actualizarBodega(id, request));
    }
    //Delete Mapping
    @DeleteMapping("/desactivar/{id}")
    public ResponseEntity<String> deleteBodega(@PathVariable Long id){
        return ResponseEntity.ok(bodegaService.desactivarBodega(id));
    }
}
