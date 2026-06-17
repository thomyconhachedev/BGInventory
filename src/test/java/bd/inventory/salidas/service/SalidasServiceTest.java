package bd.inventory.salidas.service;

import bd.inventory.salidas.config.StockClient;
import bd.inventory.salidas.dto.request.CreateSalidaRequest;
import bd.inventory.salidas.dto.request.UpdateStockRequest;
import bd.inventory.salidas.dto.response.SalidaResponse;
import bd.inventory.salidas.model.Salida;
import bd.inventory.salidas.repository.ISalidaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SalidaService - pruebas unitarias")
class SalidaServiceTest {

    @Mock
    private ISalidaRepository salidaRepository;
    @Mock
    private StockClient stockClient;

    @InjectMocks
    private SalidaService salidaService;

    private Salida salidaExistente;

    @BeforeEach
    void setUp() {
        salidaExistente = Salida.builder()
                .idSalida(1L)
                .fechaSalida("2026-01-01T10:00:00")
                .cantidadSalida(20)
                .idProd(10L)
                .idBod(20L)
                .idProv(5L)
                .build();
    }

    @Test
    @DisplayName("crearSalida: con stock suficiente registra la salida y descuenta el stock")
    void crearSalida_stockSuficiente_registraYDescuentaStock() {
        // Given
        CreateSalidaRequest request = CreateSalidaRequest.builder()
                .cantidadSalida(20)
                .idProd(10L)
                .idBod(20L)
                .idProv(5L)
                .build();
        when(stockClient.obtenerStock(10L, 20L)).thenReturn(50);
        when(salidaRepository.save(any(Salida.class))).thenReturn(salidaExistente);

        // When
        SalidaResponse response = salidaService.crearSalida(request);

        // Then
        assertNotNull(response);
        assertEquals(20, response.getCantidadSalida());

        ArgumentCaptor<UpdateStockRequest> captor = ArgumentCaptor.forClass(UpdateStockRequest.class);
        verify(stockClient).updateStock(captor.capture());
        assertEquals(-20, captor.getValue().getDelta());
    }

    @Test
    @DisplayName("crearSalida: con stock insuficiente lanza IllegalStateException y no registra nada")
    void crearSalida_stockInsuficiente_lanzaExcepcion() {
        // Given
        CreateSalidaRequest request = CreateSalidaRequest.builder()
                .cantidadSalida(100)
                .idProd(10L)
                .idBod(20L)
                .idProv(5L)
                .build();
        when(stockClient.obtenerStock(10L, 20L)).thenReturn(50);

        // When / Then
        assertThrows(IllegalStateException.class, () -> salidaService.crearSalida(request));
        verify(salidaRepository, never()).save(any());
        verify(stockClient, never()).updateStock(any());
    }

    @Test
    @DisplayName("crearSalida: con stock exactamente igual a la cantidad solicitada permite la salida")
    void crearSalida_stockIgualACantidadSolicitada_permiteLaSalida() {
        CreateSalidaRequest request = CreateSalidaRequest.builder()
                .cantidadSalida(50)
                .idProd(10L)
                .idBod(20L)
                .idProv(5L)
                .build();
        when(stockClient.obtenerStock(10L, 20L)).thenReturn(50);
        when(salidaRepository.save(any(Salida.class))).thenReturn(salidaExistente);

        SalidaResponse response = salidaService.crearSalida(request);

        assertNotNull(response);
        verify(salidaRepository).save(any(Salida.class));
    }

    @Test
    @DisplayName("mostrarSalidas: retorna el listado completo de salidas")
    void mostrarSalidas_retornaListadoCompleto() {
        when(salidaRepository.findAll()).thenReturn(List.of(salidaExistente));

        List<SalidaResponse> resultado = salidaService.mostrarSalidas();

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("mostrarSalidaId: id existente retorna la salida correspondiente")
    void mostrarSalidaId_idExistente_retornaSalida() {
        when(salidaRepository.findById(1L)).thenReturn(Optional.of(salidaExistente));

        SalidaResponse response = salidaService.mostrarSalidaId(1L);

        assertEquals(1L, response.getIdSalida());
    }

    @Test
    @DisplayName("mostrarSalidaId: id inexistente lanza RuntimeException")
    void mostrarSalidaId_idInexistente_lanzaExcepcion() {
        when(salidaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> salidaService.mostrarSalidaId(99L));
    }

    @Test
    @DisplayName("mostrarSalidasIdProd: retorna las salidas de un producto")
    void mostrarSalidasIdProd_productoConSalidas_retornaListado() {
        when(salidaRepository.findAllByIdProd(10L)).thenReturn(List.of(salidaExistente));

        List<SalidaResponse> resultado = salidaService.mostrarSalidasIdProd(10L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("mostrarSalidasIdBod: retorna las salidas de una bodega")
    void mostrarSalidasIdBod_bodegaConSalidas_retornaListado() {
        when(salidaRepository.findAllByIdBod(20L)).thenReturn(List.of(salidaExistente));

        List<SalidaResponse> resultado = salidaService.mostrarSalidasIdBod(20L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("mostrarSalidasIdProv: retorna las salidas de un proveedor")
    void mostrarSalidasIdProv_proveedorConSalidas_retornaListado() {
        when(salidaRepository.findAllByIdProv(5L)).thenReturn(List.of(salidaExistente));

        List<SalidaResponse> resultado = salidaService.mostrarSalidasIdProv(5L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("eliminarSalida: revierte el stock con delta positivo y elimina el registro")
    void eliminarSalida_idExistente_reviertesStockYElimina() {
        when(salidaRepository.findByIdSalida(1L)).thenReturn(Optional.of(salidaExistente));

        String resultado = salidaService.eliminarSalida(1L);

        assertEquals("Salida eliminada exitosamente", resultado);

        ArgumentCaptor<UpdateStockRequest> captor = ArgumentCaptor.forClass(UpdateStockRequest.class);
        verify(stockClient).updateStock(captor.capture());
        assertEquals(20, captor.getValue().getDelta());
        verify(salidaRepository).removeByIdSalida(1L);
    }

    @Test
    @DisplayName("eliminarSalida: id inexistente lanza RuntimeException y no afecta el stock")
    void eliminarSalida_idInexistente_lanzaExcepcion() {
        when(salidaRepository.findByIdSalida(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> salidaService.eliminarSalida(99L));
        verify(stockClient, never()).updateStock(any());
        verify(salidaRepository, never()).removeByIdSalida(any());
    }
}
