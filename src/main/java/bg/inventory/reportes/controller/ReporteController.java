package bg.inventory.reportes.controller;

import bg.inventory.reportes.dto.reponse.ReporteEntradaResponse;
import bg.inventory.reportes.dto.reponse.ReporteSalidaResponse;
import bg.inventory.reportes.dto.reponse.ReporteStockResponse;
import bg.inventory.reportes.service.ReporteService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
@AllArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    public ResponseEntity<List<ReporteStockResponse>> getAllStockReports(){
        return ResponseEntity.ok(reporteService.reporteStock());
    }
    public ResponseEntity<List<ReporteEntradaResponse>> getAllEntradasReports(){
        return ResponseEntity.ok(reporteService.reporteEntrada());
    }
    public ResponseEntity<List<ReporteSalidaResponse>> getAllSalidasReports(){
        return ResponseEntity.ok(reporteService.reporteSalida());
    }
}
