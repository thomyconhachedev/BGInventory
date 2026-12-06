package bd.inventory.entradas.controller;

import bd.inventory.entradas.dto.request.CreateEntradaRequest;
import bd.inventory.entradas.dto.response.EntradaResponse;
import bd.inventory.entradas.service.EntradaService;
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

@Tag(name = "Entradas", description = "Gestión de entradas de productos al inventario")
@RestController
@RequestMapping("/api/v1/entrada")
@RequiredArgsConstructor
public class EntradaController {

    private final EntradaService entradaService;

    // ─── GET ────────────────────────────────────────────────────────────────

    @Operation(summary = "Listar todas las entradas", description = "Retorna el historial completo de entradas al inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido exitosamente",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EntradaResponse.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/entradas")
    public ResponseEntity<List<EntradaResponse>> getAllEntradas() {
        return ResponseEntity.ok(entradaService.mostrarEntradas());
    }

    @Operation(summary = "Buscar entrada por ID", description = "Retorna una entrada específica dado su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada encontrada",
                    content = @Content(schema = @Schema(implementation = EntradaResponse.class))),
            @ApiResponse(responseCode = "404", description = "Entrada no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/id/{id}")
    public ResponseEntity<EntradaResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(entradaService.buscarPorId(id));
    }

    @Operation(summary = "Buscar entradas por producto", description = "Retorna todas las entradas asociadas a un producto específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entradas del producto encontradas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EntradaResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/idProd/{idProd}")
    public ResponseEntity<List<EntradaResponse>> getByIdProd(@PathVariable Long idProd) {
        return ResponseEntity.ok(entradaService.buscarPorIdProd(idProd));
    }

    @Operation(summary = "Buscar entradas por bodega", description = "Retorna todas las entradas registradas en una bodega específica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entradas de la bodega encontradas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EntradaResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/idBod/{idBod}")
    public ResponseEntity<List<EntradaResponse>> getByIdBod(@PathVariable Long idBod) {
        return ResponseEntity.ok(entradaService.buscarPorIdBod(idBod));
    }

    @Operation(summary = "Buscar entradas por proveedor", description = "Retorna todas las entradas asociadas a un proveedor específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entradas del proveedor encontradas",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EntradaResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/idProv/{idProv}")
    public ResponseEntity<List<EntradaResponse>> getByIdProv(@PathVariable Long idProv) {
        return ResponseEntity.ok(entradaService.buscarPorIdProv(idProv));
    }

    // ─── POST ───────────────────────────────────────────────────────────────

    @Operation(summary = "Crear entrada", description = "Registra una nueva entrada de producto al inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Entrada creada exitosamente",
                    content = @Content(schema = @Schema(implementation = EntradaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/crearEntrada")
    public ResponseEntity<EntradaResponse> createEntrada(@RequestBody @Valid CreateEntradaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entradaService.crearEntrada(request));
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────

    @Operation(summary = "Eliminar entrada", description = "Elimina un registro de entrada por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada eliminada exitosamente",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Entrada no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<String> deleteEntrada(@PathVariable Long id) {
        return ResponseEntity.ok(entradaService.eliminarEntrada(id));
    }
}