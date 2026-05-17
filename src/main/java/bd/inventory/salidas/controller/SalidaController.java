package bd.inventory.salidas.controller;

import bd.inventory.salidas.dto.request.CreateSalidaRequest;
import bd.inventory.salidas.dto.request.UpdateSalidaRequest;
import bd.inventory.salidas.dto.response.SalidaResponse;
import bd.inventory.salidas.service.SalidaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/salida")
@RequiredArgsConstructor
public class SalidaController {

    private final SalidaService salidaService;

    //Get Mapping's
    @GetMapping("/salidas")
    public ResponseEntity<List<SalidaResponse>> getAllSalidas(){
        return ResponseEntity.ok(salidaService.mostrarSalidas());
    }
    @GetMapping("/id/{id}")
    public ResponseEntity<SalidaResponse> getSalidaById(@PathVariable Long id){
        return ResponseEntity.ok(salidaService.mostrarSalidaId(id));
    }
    @GetMapping("/producto/{idProd}")
    public ResponseEntity<List<SalidaResponse>> getAllSalidasByIdProd(@PathVariable Long idProd){
        return ResponseEntity.ok(salidaService.mostrarSalidasIdProd(idProd));
    }
    @GetMapping("/bodega/{idBod}")
    public ResponseEntity<List<SalidaResponse>> getAllSalidasByIdBod(@PathVariable Long idBod){
        return ResponseEntity.ok(salidaService.mostrarSalidasIdBod(idBod));
    }
    @GetMapping("/proveedor/{idProv}")
    public ResponseEntity<List<SalidaResponse>> getAllSalidasByIdProv(@PathVariable Long idProv){
        return ResponseEntity.ok(salidaService.mostrarSalidasIdProv(idProv));
    }
    //Post Mapping
    @PostMapping("/crearSalida")
    public ResponseEntity<SalidaResponse> createSalida(@RequestBody @Valid CreateSalidaRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(salidaService.crearSalida(request));
    }
    //Delete Mapping
    @DeleteMapping("/eliminarSalida/{id}")
    public ResponseEntity<String> deleteSalida(@PathVariable Long id){
        return ResponseEntity.ok(salidaService.eliminarSalida(id));
    }
    //Patch Mapping
    @PatchMapping("/editar/{id}")
    public ResponseEntity<SalidaResponse> updateSalida(@PathVariable Long id, @RequestBody UpdateSalidaRequest request){
        return ResponseEntity.ok(salidaService.editarSalida(id,request));
    }

}
