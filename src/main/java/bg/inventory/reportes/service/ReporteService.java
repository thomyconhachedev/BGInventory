package bg.inventory.reportes.service;

import bg.inventory.reportes.client.EntradaClient;
import bg.inventory.reportes.client.SalidaClient;
import bg.inventory.reportes.client.StockClient;
import bg.inventory.reportes.dto.reponse.ReporteConsolidadoResponse;
import bg.inventory.reportes.dto.reponse.ReporteEntradaResponse;
import bg.inventory.reportes.dto.reponse.ReporteSalidaResponse;
import bg.inventory.reportes.dto.reponse.ReporteStockResponse;
import bg.inventory.reportes.repository.IReporteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ReporteService {

    private final IReporteRepository reporteRepository;
    private final StockClient stockClient;
    private final EntradaClient entradaClient;
    private final SalidaClient salidaClient;

    //guardar reportes
    /*
    //Mostrar reportes stock
    public void guardarReportes(){
        reporteRepository.save()
    }
     */
    public List<ReporteStockResponse> reporteStock(){
        return stockClient.reporteStock();
    }
    //Mostrar reportes entrada
    public List<ReporteEntradaResponse> reporteEntrada(){
        return entradaClient.reporteEntrada();
    }
    //Mostrar reportes salida
    public List<ReporteSalidaResponse> reporteSalida(){
        return salidaClient.reporteSalida();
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
