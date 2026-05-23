package bg.inventory.reportes.service;

import bg.inventory.reportes.client.EntradaClient;
import bg.inventory.reportes.client.SalidaClient;
import bg.inventory.reportes.client.StockClient;
import bg.inventory.reportes.dto.reponse.*;
import bg.inventory.reportes.model.Reporte;
import bg.inventory.reportes.model.TipoReporte;
import bg.inventory.reportes.repository.IReporteRepository;
import bg.inventory.reportes.repository.ITipoReporteRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ReporteService {

    private final IReporteRepository reporteRepository;
    private final ITipoReporteRepository tipoReporteRepository;
    private final StockClient stockClient;
    private final EntradaClient entradaClient;
    private final SalidaClient salidaClient;

    public List<ReporteResponse> allReports(){
        log.info("Mostrando todos los reportes guardados en la base de datos");
        return reporteRepository.findAll()
                .stream()
                .map(reporte -> ReporteResponse.builder()
                        .idReporte(reporte.getIdReporte())
                        .fechaReporte(reporte.getFechaReporte())
                        .idEntrada(reporte.getIdEntrada())
                        .idSalida(reporte.getIdSalida())
                        .idStock(reporte.getIdStock())
                        .tipoReporte(reporte.getTipoReporte())
                        .build())
                .collect(Collectors.toList());
    }
    //Guardar Reporte
    private void guardarReporte(Long idEntrada, Long idSalida, Long idStock, String tipo) {
        TipoReporte tipoReporte = tipoReporteRepository.findByNombreTipo(tipo)
                .orElseThrow(() -> new RuntimeException("Tipo de reporte no encontrado: " + tipo));

        Reporte reporte = Reporte.builder()
                .fechaReporte(String.valueOf(LocalDateTime.now()))
                .idEntrada(idEntrada)
                .idSalida(idSalida)
                .idStock(idStock)
                .tipoReporte(tipoReporte)
                .build();
        reporteRepository.save(reporte);
        log.info("Reporte tipo {} guardado correctamente", tipo);
    }
    //Mostrar reportes stock
    public List<ReporteStockResponse> reporteStock() {
        List<ReporteStockResponse> stocks = stockClient.reporteStock();
        guardarReporte(null, null, null, "STOCK");
        return stocks;
    }

    public List<ReporteEntradaResponse> reporteEntrada() {
        List<ReporteEntradaResponse> entradas = entradaClient.reporteEntrada();
        entradas.forEach(e -> guardarReporte(e.getIdEntrada(), null, null, "ENTRADA"));
        return entradas;
    }

    public List<ReporteSalidaResponse> reporteSalida() {
        List<ReporteSalidaResponse> salidas = salidaClient.reporteSalida();
        salidas.forEach(s -> guardarReporte(null, s.getIdSalida(), null, "SALIDA"));
        return salidas;
    }
    public List<ReporteConsolidadoResponse> reporteConsolidado() {

        List<ReporteStockResponse> stock = stockClient.reporteStock();
        List<ReporteEntradaResponse> entradas = entradaClient.reporteEntrada();
        List<ReporteSalidaResponse> salidas = salidaClient.reporteSalida();

        return stock.stream()
                .map(s -> {
                    // suma todas las entradas de ese producto en esa bodega
                    int totalEntradas = entradas.stream()
                            .filter(e -> e.getIdProd().equals(s.getIdProd())
                                    && e.getIdBod().equals(s.getIdBod()))
                            .mapToInt(ReporteEntradaResponse::getCantidadEntrada)
                            .sum();

                    // cuenta cuántas operaciones de entrada hubo
                    int movEntradas = (int) entradas.stream()
                            .filter(e -> e.getIdProd().equals(s.getIdProd())
                                    && e.getIdBod().equals(s.getIdBod()))
                            .count();

                    // suma todas las salidas de ese producto en esa bodega
                    int totalSalidas = salidas.stream()
                            .filter(sa -> sa.getIdProd().equals(s.getIdProd())
                                    && sa.getIdBod().equals(s.getIdBod()))
                            .mapToInt(ReporteSalidaResponse::getCantidadSalida)
                            .sum();

                    // cuenta cuántas operaciones de salida hubo
                    int movSalidas = (int) salidas.stream()
                            .filter(sa -> sa.getIdProd().equals(s.getIdProd())
                                    && sa.getIdBod().equals(s.getIdBod()))
                            .count();

                    return ReporteConsolidadoResponse.builder()
                            .idProd(s.getIdProd())
                            .idBod(s.getIdBod())
                            .stockActual(s.getCantidad())
                            .totalEntradas(totalEntradas)
                            .cantidadMovEntradas(movEntradas)
                            .totalSalidas(totalSalidas)
                            .cantidadMovSalidas(movSalidas)
                            .build();
                })
                .collect(Collectors.toList());

    }}
