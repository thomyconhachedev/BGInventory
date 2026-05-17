package bd.inventory.entradas.controller;

import bd.inventory.entradas.dto.request.CreateEntradaRequest;
import bd.inventory.entradas.dto.request.UpdateEntradaRequest;
import bd.inventory.entradas.dto.response.EntradaResponse;
import bd.inventory.entradas.service.EntradaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/entrada")
@RequiredArgsConstructor
public class EntradaController {

    private final EntradaService entradaService;

    //Get Mapping's
    @GetMapping("/entradas")
    public ResponseEntity<List<EntradaResponse>> getAllEntradas(){
        return ResponseEntity.ok(entradaService.mostrarEntradas());
    }
    @GetMapping("/id/{id}")
    public ResponseEntity<EntradaResponse> getById(@PathVariable Long id){
        return ResponseEntity.ok(entradaService.buscarPorId(id));
    }
    @GetMapping("/idProd/{idProd}")
    public ResponseEntity<List<EntradaResponse>> getByIdProd(@PathVariable Long idProd){
        return ResponseEntity.ok(entradaService.buscarPorIdProd(idProd));
    }
    @GetMapping("/idBod/{idBod}")
    public ResponseEntity<List<EntradaResponse>> getByIdBod(@PathVariable Long idBod){
        return ResponseEntity.ok(entradaService.buscarPorIdBod(idBod));
    }
    @GetMapping("/idProv/{idProv}")
    public ResponseEntity<List<EntradaResponse>> getByIdProv(@PathVariable Long idProv){
        return ResponseEntity.ok(entradaService.buscarPorIdProv(idProv));
    }
    //Post Mapping
    @PostMapping("/crearEntrada")
    public ResponseEntity<EntradaResponse> createEntrada(@RequestBody @Valid CreateEntradaRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(entradaService.crearEntrada(request));
    }
    //Patch Mapping
    @PatchMapping("/editar/{id}")
    public ResponseEntity<EntradaResponse> updateEntrada(@PathVariable Long id, @RequestBody UpdateEntradaRequest request){
        return ResponseEntity.ok(entradaService.editarEntrada(id, request));
    }
    //Delete Mapping
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<String> deleteEntrada(@PathVariable Long id){
        return ResponseEntity.ok(entradaService.eliminarEntrada(id));
    }
}