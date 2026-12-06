package bd.inventory.salidas.controller;

import bd.inventory.salidas.dto.request.CreateSalidaRequest;
import bd.inventory.salidas.dto.response.SalidaResponse;
import bd.inventory.salidas.service.SalidaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Salidas", description = "Gestión de salidas de productos del inventario")
@RestController
@RequestMapping("/api/v1/salida")
@RequiredArgsConstructor
public class SalidaController {

    private final SalidaService salidaService;

    // ─── GET ────────────────────────────────────────────────────────────────

    @Operation(summary = "Listar todas las salidas", description = "Retorna el historial completo de salidas del inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido exitosamente",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SalidaResponse.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/salidas")
    public ResponseEntity<List<SalidaResponse>> getAllSalidas() {
        return ResponseEntity.ok(salidaService.mostrarSalidas());
    }

    @Operation(summary = "Buscar salida por ID", description = "Retorna una salida específica dado su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salida encontrada",
                    content = @Content(schema = @Schema(implementation = SalidaResponse.class))),
            @ApiResponse(responseCode = "404", description = "Salida no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/id/{id}")
    public ResponseEntity<SalidaResponse> getSalidaById(@PathVariable Long id) {
        return ResponseEntity.ok(salidaService.mostrarSalidaId(id));
    }

    @Operation(summary = "Buscar salidas por producto", description = "Retorna todas las salidas asociadas a un producto específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salidas del producto encontradas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SalidaResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/producto/{idProd}")
    public ResponseEntity<List<SalidaResponse>> getAllSalidasByIdProd(@PathVariable Long idProd) {
        return ResponseEntity.ok(salidaService.mostrarSalidasIdProd(idProd));
    }

    @Operation(summary = "Buscar salidas por bodega", description = "Retorna todas las salidas registradas en una bodega específica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salidas de la bodega encontradas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SalidaResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/bodega/{idBod}")
    public ResponseEntity<List<SalidaResponse>> getAllSalidasByIdBod(@PathVariable Long idBod) {
        return ResponseEntity.ok(salidaService.mostrarSalidasIdBod(idBod));
    }

    @Operation(summary = "Buscar salidas por proveedor", description = "Retorna todas las salidas asociadas a un proveedor específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salidas del proveedor encontradas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SalidaResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/proveedor/{idProv}")
    public ResponseEntity<List<SalidaResponse>> getAllSalidasByIdProv(@PathVariable Long idProv) {
        return ResponseEntity.ok(salidaService.mostrarSalidasIdProv(idProv));
    }

    // ─── POST ───────────────────────────────────────────────────────────────

    @Operation(summary = "Crear salida", description = "Registra una nueva salida de producto del inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Salida creada exitosamente",
                    content = @Content(schema = @Schema(implementation = SalidaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/crearSalida")
    public ResponseEntity<SalidaResponse> createSalida(@RequestBody @Valid CreateSalidaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(salidaService.crearSalida(request));
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────

    @Operation(summary = "Eliminar salida", description = "Elimina un registro de salida por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salida eliminada exitosamente",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Salida no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/eliminarSalida/{id}")
    public ResponseEntity<String> deleteSalida(@PathVariable Long id) {
        return ResponseEntity.ok(salidaService.eliminarSalida(id));
    }
}