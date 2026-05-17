package bg.inventory.reportes.service;

import bg.inventory.reportes.client.EntradaClient;
import bg.inventory.reportes.client.SalidaClient;
import bg.inventory.reportes.client.StockClient;
import bg.inventory.reportes.dto.reponse.ReporteEntradaResponse;
import bg.inventory.reportes.dto.reponse.ReporteSalidaResponse;
import bg.inventory.reportes.dto.reponse.ReporteStockResponse;
import bg.inventory.reportes.model.Reporte;
import bg.inventory.reportes.repository.IReporteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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

}
