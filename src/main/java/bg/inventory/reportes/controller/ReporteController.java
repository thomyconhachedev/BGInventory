package bg.inventory.reportes.controller;

import bg.inventory.reportes.dto.reponse.*;
import bg.inventory.reportes.service.ReporteService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@AllArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;
    @GetMapping("/allReportes")
    public ResponseEntity<List<ReporteResponse>> getAllReports(){
        return ResponseEntity.ok(reporteService.allReports());
    }
    @GetMapping("/stock")
    public ResponseEntity<List<ReporteStockResponse>> getAllStockReports(){
        return ResponseEntity.ok(reporteService.reporteStock());
    }
    @GetMapping("/entradas")
    public ResponseEntity<List<ReporteEntradaResponse>> getAllEntradasReports(){
        return ResponseEntity.ok(reporteService.reporteEntrada());
    }
    @GetMapping("/salidas")
    public ResponseEntity<List<ReporteSalidaResponse>> getAllSalidasReports(){
        return ResponseEntity.ok(reporteService.reporteSalida());
    }
    @GetMapping("/consolidado")
    public ResponseEntity<List<ReporteConsolidadoResponse>> getReporteConsolidado() {
        return ResponseEntity.ok(reporteService.reporteConsolidado());
    }
}
