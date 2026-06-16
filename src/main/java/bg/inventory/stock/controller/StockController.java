package bg.inventory.stock.controller;

import bg.inventory.stock.dto.request.AjustarStockRequest;
import bg.inventory.stock.dto.request.CreateStockRequest;
import bg.inventory.stock.dto.response.StockResponse;
import bg.inventory.stock.service.StockService;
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

@Tag(name = "Stock", description = "Gestión de stock por producto y bodega")
@RequestMapping("/api/v1/stock")
@RestController
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @Operation(summary = "Buscar stock por ID", description = "Retorna el stock por ID, esté activo o no")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock encontrado",
                    content = @Content(schema = @Schema(implementation = StockResponse.class))),
            @ApiResponse(responseCode = "404", description = "Stock no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/id/{id}")
    public ResponseEntity<StockResponse> getStockById(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.getById(id));
    }

    @Operation(summary = "Buscar stock activo por ID", description = "Retorna el stock por ID solo si está activo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock activo encontrado",
                    content = @Content(schema = @Schema(implementation = StockResponse.class))),
            @ApiResponse(responseCode = "404", description = "Stock no encontrado o inactivo", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/buscarId/{id}")
    public ResponseEntity<StockResponse> getStockByIdActivo(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.getByIdActivo(id));
    }

    @Operation(summary = "Listar todo el stock", description = "Retorna todo el stock registrado, activo e inactivo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado completo obtenido",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StockResponse.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/all")
    public ResponseEntity<List<StockResponse>> getAll() {
        return ResponseEntity.ok(stockService.getAllStock());
    }

    @Operation(summary = "Listar stock activo", description = "Retorna únicamente el stock con estado activo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de stock activo obtenido",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StockResponse.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/allStock")
    public ResponseEntity<List<StockResponse>> getAllStock() {
        return ResponseEntity.ok(stockService.findByActivoTrue());
    }

    @Operation(summary = "Buscar stock por bodega", description = "Retorna todo el stock asociado a una bodega específica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock de la bodega encontrado",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StockResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Bodega no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/bod/{idBod}")
    public ResponseEntity<List<StockResponse>> getStockByIdBod(@PathVariable Long idBod) {
        return ResponseEntity.ok(stockService.getByBod(idBod));
    }

    @Operation(summary = "Buscar stock por producto", description = "Retorna todo el stock asociado a un producto específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock del producto encontrado",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = StockResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/prod/{idProd}")
    public ResponseEntity<List<StockResponse>> getStockByProduct(@PathVariable Long idProd) {
        return ResponseEntity.ok(stockService.getByProduct(idProd));
    }

    @Operation(summary = "Buscar stock por producto y bodega", description = "Retorna el stock de un producto específico en una bodega específica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock encontrado",
                    content = @Content(schema = @Schema(implementation = StockResponse.class))),
            @ApiResponse(responseCode = "404", description = "Combinación producto/bodega no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/idBodega/{idBod}/idProducto/{idProd}")
    public ResponseEntity<StockResponse> getStockByProdBod(@PathVariable Long idBod, @PathVariable Long idProd) {
        return ResponseEntity.ok(stockService.getByProdBod(idProd, idBod));
    }

    @Operation(summary = "Obtener cantidad en stock", description = "Retorna la cantidad disponible de un producto en una bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cantidad obtenida",
                    content = @Content(schema = @Schema(implementation = Integer.class))),
            @ApiResponse(responseCode = "404", description = "Stock no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/obtenerStock/idProducto/{idProd}/idBodega/{idBod}")
    public ResponseEntity<Integer> obtenerStock(@PathVariable Long idProd, @PathVariable Long idBod) {
        return ResponseEntity.ok(stockService.obtenerStock(idProd, idBod));
    }

    @Operation(summary = "Crear stock", description = "Registra un nuevo stock para un producto en una bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Stock creado exitosamente",
                    content = @Content(schema = @Schema(implementation = StockResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/create")
    public ResponseEntity<StockResponse> createStock(@RequestBody @Valid CreateStockRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockService.createStock(request));
    }
    @Operation(summary = "Ajustar stock", description = "Aumenta o disminuye el stock de un producto en una bodega según el delta indicado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock ajustado exitosamente",
                    content = @Content(schema = @Schema(implementation = StockResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Stock no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PatchMapping("/ajustar")
    public ResponseEntity<StockResponse> updateStock(@RequestBody @Valid AjustarStockRequest request) {
        return ResponseEntity.ok(stockService.updateStock(request.getIdProd(), request.getIdBod(), request.getDelta()));
    }
    @Operation(summary = "Eliminar stock", description = "Elimina (o desactiva) un registro de stock por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock eliminado exitosamente",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Stock no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<String> deleteStock(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.deleteStock(id));
    }
}