package bg.inventory.reportes.service;


import bg.inventory.reportes.client.EntradaClient;
import bg.inventory.reportes.client.SalidaClient;
import bg.inventory.reportes.client.StockClient;
import bg.inventory.reportes.dto.reponse.*;
import bg.inventory.reportes.model.Reporte;
import bg.inventory.reportes.model.TipoReporte;
import bg.inventory.reportes.repository.IReporteRepository;
import bg.inventory.reportes.repository.ITipoReporteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReporteService - pruebas unitarias")
class ReporteServiceTest {

    @Mock
    private IReporteRepository reporteRepository;
    @Mock
    private ITipoReporteRepository tipoReporteRepository;
    @Mock
    private StockClient stockClient;
    @Mock
    private EntradaClient entradaClient;
    @Mock
    private SalidaClient salidaClient;

    @InjectMocks
    private ReporteService reporteService;

    private TipoReporte tipoStock;

    @BeforeEach
    void setUp() {
        tipoStock = TipoReporte.builder().idTipo(1L).nombreTipo("STOCK").build();
    }

    @Test
    @DisplayName("reporteStock: obtiene el stock remoto y registra un reporte de tipo STOCK")
    void reporteStock_obtieneDatosYRegistraReporte() {
        // Given
        List<ReporteStockResponse> stockRemoto = List.of(
                ReporteStockResponse.builder().idProd(10L).idBod(20L).cantidad(50).build()
        );
        when(stockClient.reporteStock()).thenReturn(stockRemoto);
        when(tipoReporteRepository.findByNombreTipo("STOCK")).thenReturn(Optional.of(tipoStock));

        // When
        List<ReporteStockResponse> resultado = reporteService.reporteStock();

        // Then
        assertEquals(1, resultado.size());
        verify(reporteRepository).save(any(Reporte.class));
    }

    @Test
    @DisplayName("reporteStock: si el tipo de reporte no existe lanza RuntimeException")
    void reporteStock_tipoReporteNoExiste_lanzaExcepcion() {
        when(stockClient.reporteStock()).thenReturn(List.of());
        when(tipoReporteRepository.findByNombreTipo("STOCK")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reporteService.reporteStock());
    }

    @Test
    @DisplayName("reporteConsolidado: calcula correctamente totales y conteos de movimientos por producto/bodega")
    void reporteConsolidado_calculaTotalesPorProductoYBodega() {
        // Given: un stock con dos entradas y una salida para el mismo producto/bodega
        List<ReporteStockResponse> stock = List.of(
                ReporteStockResponse.builder().idProd(10L).idBod(20L).cantidad(80).build()
        );
        List<ReporteEntradaResponse> entradas = List.of(
                ReporteEntradaResponse.builder().idEntrada(1L).idProd(10L).idBod(20L).cantidadEntrada(50).build(),
                ReporteEntradaResponse.builder().idEntrada(2L).idProd(10L).idBod(20L).cantidadEntrada(30).build(),
                ReporteEntradaResponse.builder().idEntrada(3L).idProd(99L).idBod(20L).cantidadEntrada(100).build() // otro producto, no debe contar
        );
        List<ReporteSalidaResponse> salidas = List.of(
                ReporteSalidaResponse.builder().idSalida(1L).idProd(10L).idBod(20L).cantidadSalida(20).build()
        );
        when(stockClient.reporteStock()).thenReturn(stock);
        when(entradaClient.reporteEntrada()).thenReturn(entradas);
        when(salidaClient.reporteSalida()).thenReturn(salidas);

        // When
        List<ReporteConsolidadoResponse> resultado = reporteService.reporteConsolidado();

        // Then
        assertEquals(1, resultado.size());
        ReporteConsolidadoResponse consolidado = resultado.get(0);
        assertEquals(80, consolidado.getStockActual());
        assertEquals(80, consolidado.getTotalEntradas());      // 50 + 30
        assertEquals(2, consolidado.getCantidadMovEntradas());  // dos movimientos de entrada
        assertEquals(20, consolidado.getTotalSalidas());
        assertEquals(1, consolidado.getCantidadMovSalidas());
        // El reporte consolidado no persiste registros en la tabla "reportes"
        verify(reporteRepository, never()).save(any());
    }

    @Test
    @DisplayName("reporteConsolidado: producto sin movimientos retorna totales en cero")
    void reporteConsolidado_sinMovimientos_retornaCero() {
        List<ReporteStockResponse> stock = List.of(
                ReporteStockResponse.builder().idProd(11L).idBod(21L).cantidad(10).build()
        );
        when(stockClient.reporteStock()).thenReturn(stock);
        when(entradaClient.reporteEntrada()).thenReturn(List.of());
        when(salidaClient.reporteSalida()).thenReturn(List.of());

        List<ReporteConsolidadoResponse> resultado = reporteService.reporteConsolidado();

        assertEquals(0, resultado.get(0).getTotalEntradas());
        assertEquals(0, resultado.get(0).getTotalSalidas());
    }

    @Test
    @DisplayName("allReports: retorna el listado completo de reportes almacenados")
    void allReports_retornaListadoCompleto() {
        Reporte reporte = Reporte.builder()
                .idReporte(1L).fechaReporte("2026-01-01").tipoReporte(tipoStock).build();
        when(reporteRepository.findAll()).thenReturn(List.of(reporte));

        List<ReporteResponse> resultado = reporteService.allReports();

        assertEquals(1, resultado.size());
    }
}