package bg.inventory.reportes.controller;

import bg.inventory.reportes.dto.reponse.ReporteConsolidadoResponse;
import bg.inventory.reportes.dto.reponse.ReporteEntradaResponse;
import bg.inventory.reportes.dto.reponse.ReporteResponse;
import bg.inventory.reportes.dto.reponse.ReporteSalidaResponse;
import bg.inventory.reportes.dto.reponse.ReporteStockResponse;
import bg.inventory.reportes.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v1/reportes")
@AllArgsConstructor
@Tag(name = "Reportes", description = "Generacion de reportes consolidados de inventario: stock, entradas y salidas")
public class ReporteController {

    private final ReporteService reporteService;

    // Listar Reportes
    @Operation(summary = "Listar todos los reportes registrados")
    @ApiResponse(responseCode = "200", description = "Reportes obtenidos exitosamente",
            content = @Content(schema = @Schema(implementation = ReporteResponse.class)))

    @GetMapping("/allReportes")
    public ResponseEntity<CollectionModel<EntityModel<ReporteResponse>>> getAllReports() {
        List<EntityModel<ReporteResponse>> list = reporteService.allReports().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(ReporteController.class).getAllReports()).withSelfRel(),
                        linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withRel("consolidado")))
                .toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ReporteController.class).getAllReports()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).getAllStockReports()).withRel("stock"),
                linkTo(methodOn(ReporteController.class).getAllEntradasReports()).withRel("entradas"),
                linkTo(methodOn(ReporteController.class).getAllSalidasReports()).withRel("salidas"),
                linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withRel("consolidado")));
    }

    // Stock
    @Operation(summary = "Reporte de stock actual",
            description = "Genera un reporte con el stock disponible por producto y bodega")
    @ApiResponse(responseCode = "200", description = "Reporte de stock generado",
            content = @Content(schema = @Schema(implementation = ReporteStockResponse.class)))

    @GetMapping("/stock")
    public ResponseEntity<CollectionModel<EntityModel<ReporteStockResponse>>> getAllStockReports() {
        List<EntityModel<ReporteStockResponse>> list = reporteService.reporteStock().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(ReporteController.class).getAllStockReports()).withSelfRel()))
                .toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ReporteController.class).getAllStockReports()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).getAllReports()).withRel("todos"),
                linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withRel("consolidado")));
    }

    // Entradas
    @Operation(summary = "Reporte de entradas",
            description = "Genera un reporte de todas las entradas de inventario registradas")
    @ApiResponse(responseCode = "200", description = "Reporte de entradas generado",
            content = @Content(schema = @Schema(implementation = ReporteEntradaResponse.class)))

    @GetMapping("/entradas")
    public ResponseEntity<CollectionModel<EntityModel<ReporteEntradaResponse>>> getAllEntradasReports() {
        List<EntityModel<ReporteEntradaResponse>> list = reporteService.reporteEntrada().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(ReporteController.class).getAllEntradasReports()).withSelfRel()))
                .toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ReporteController.class).getAllEntradasReports()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).getAllSalidasReports()).withRel("salidas"),
                linkTo(methodOn(ReporteController.class).getAllReports()).withRel("todos"),
                linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withRel("consolidado")));
    }

    // Salidas
    @Operation(summary = "Reporte de salidas",
            description = "Genera un reporte de todas las salidas de inventario registradas")
    @ApiResponse(responseCode = "200", description = "Reporte de salidas generado",
            content = @Content(schema = @Schema(implementation = ReporteSalidaResponse.class)))

    @GetMapping("/salidas")
    public ResponseEntity<CollectionModel<EntityModel<ReporteSalidaResponse>>> getAllSalidasReports() {
        List<EntityModel<ReporteSalidaResponse>> list = reporteService.reporteSalida().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(ReporteController.class).getAllSalidasReports()).withSelfRel()))
                .toList();
        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ReporteController.class).getAllSalidasReports()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).getAllEntradasReports()).withRel("entradas"),
                linkTo(methodOn(ReporteController.class).getAllReports()).withRel("todos"),
                linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withRel("consolidado")));
    }

    // Consolidado
    @Operation(summary = "Reporte consolidado",
            description = "Genera un reporte consolidado que integra stock, entradas y salidas")
    @ApiResponse(responseCode = "200", description = "Reporte consolidado generado",
            content = @Content(schema = @Schema(implementation = ReporteConsolidadoResponse.class)))

    @GetMapping("/consolidado")
    public ResponseEntity<CollectionModel<EntityModel<ReporteConsolidadoResponse>>> getReporteConsolidado() {
        List<EntityModel<ReporteConsolidadoResponse>> list = reporteService.reporteConsolidado().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withSelfRel()))
                .toList();

        return ResponseEntity.ok(CollectionModel.of(list,
                linkTo(methodOn(ReporteController.class).getReporteConsolidado()).withSelfRel(),
                linkTo(methodOn(ReporteController.class).getAllStockReports()).withRel("stock"),
                linkTo(methodOn(ReporteController.class).getAllEntradasReports()).withRel("entradas"),
                linkTo(methodOn(ReporteController.class).getAllSalidasReports()).withRel("salidas"),
                linkTo(methodOn(ReporteController.class).getAllReports()).withRel("todos")));
    }
}