package bd.inventory.entradas.service;

import bd.inventory.entradas.client.StockClient;
import bd.inventory.entradas.dto.request.CreateEntradaRequest;
import bd.inventory.entradas.dto.request.UpdateStockRequest;
import bd.inventory.entradas.dto.response.EntradaResponse;
import bd.inventory.entradas.model.Entrada;
import bd.inventory.entradas.repository.IEntradaRepository;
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
@DisplayName("EntradaService - pruebas unitarias")
class EntradaServiceTest {

    @Mock
    private IEntradaRepository entradaRepository;
    @Mock
    private StockClient stockClient;

    @InjectMocks
    private EntradaService entradaService;

    private Entrada entradaExistente;

    @BeforeEach
    void setUp() {
        entradaExistente = Entrada.builder()
                .idEntrada(1L)
                .fechaEntrada("2026-01-01T10:00:00")
                .cantidadEntrada(30)
                .idProd(10L)
                .idBod(20L)
                .idProv(5L)
                .build();
    }

    @Test
    @DisplayName("crearEntrada: registra la entrada y notifica el incremento de stock con delta positivo")
    void crearEntrada_datosValidos_actualizaStockConDeltaPositivo() {
        // Given
        CreateEntradaRequest request = CreateEntradaRequest.builder()
                .cantidadEntrada(30)
                .idProd(10L)
                .idBod(20L)
                .idProv(5L)
                .build();
        when(entradaRepository.save(any(Entrada.class))).thenReturn(entradaExistente);

        // When
        EntradaResponse response = entradaService.crearEntrada(request);

        // Then
        assertNotNull(response);
        assertEquals(30, response.getCantidadEntrada());

        ArgumentCaptor<UpdateStockRequest> captor = ArgumentCaptor.forClass(UpdateStockRequest.class);
        verify(stockClient).updateStock(captor.capture());
        assertEquals(30, captor.getValue().getDelta());
        assertEquals(10L, captor.getValue().getIdProd());
        assertEquals(20L, captor.getValue().getIdBod());
    }

    @Test
    @DisplayName("mostrarEntradas: retorna el listado completo de entradas registradas")
    void mostrarEntradas_retornaListadoCompleto() {
        when(entradaRepository.findAll()).thenReturn(List.of(entradaExistente));

        List<EntradaResponse> resultado = entradaService.mostrarEntradas();

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("buscarPorId: id existente retorna la entrada correspondiente")
    void buscarPorId_idExistente_retornaEntrada() {
        when(entradaRepository.findById(1L)).thenReturn(Optional.of(entradaExistente));

        EntradaResponse response = entradaService.buscarPorId(1L);

        assertEquals(1L, response.getIdEntrada());
    }

    @Test
    @DisplayName("buscarPorId: id inexistente lanza RuntimeException")
    void buscarPorId_idInexistente_lanzaExcepcion() {
        when(entradaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> entradaService.buscarPorId(99L));
    }

    @Test
    @DisplayName("buscarPorIdProd: retorna las entradas asociadas a un producto")
    void buscarPorIdProd_productoConEntradas_retornaListado() {
        when(entradaRepository.findAllByIdProd(10L)).thenReturn(List.of(entradaExistente));

        List<EntradaResponse> resultado = entradaService.buscarPorIdProd(10L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getIdProd());
    }

    @Test
    @DisplayName("buscarPorIdBod: retorna las entradas asociadas a una bodega")
    void buscarPorIdBod_bodegaConEntradas_retornaListado() {
        when(entradaRepository.findAllByIdBod(20L)).thenReturn(List.of(entradaExistente));

        List<EntradaResponse> resultado = entradaService.buscarPorIdBod(20L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("buscarPorIdProv: retorna las entradas asociadas a un proveedor")
    void buscarPorIdProv_proveedorConEntradas_retornaListado() {
        when(entradaRepository.findAllByIdProv(5L)).thenReturn(List.of(entradaExistente));

        List<EntradaResponse> resultado = entradaService.buscarPorIdProv(5L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("eliminarEntrada: revierte el stock con delta negativo y elimina el registro")
    void eliminarEntrada_idExistente_reviertesStockYElimina() {
        when(entradaRepository.findById(1L)).thenReturn(Optional.of(entradaExistente));

        String resultado = entradaService.eliminarEntrada(1L);

        assertEquals("Entrada eliminada correctamente", resultado);

        ArgumentCaptor<UpdateStockRequest> captor = ArgumentCaptor.forClass(UpdateStockRequest.class);
        verify(stockClient).updateStock(captor.capture());
        assertEquals(-30, captor.getValue().getDelta());
        verify(entradaRepository).removeByIdEntrada(1L);
    }

    @Test
    @DisplayName("eliminarEntrada: id inexistente lanza RuntimeException y no afecta el stock")
    void eliminarEntrada_idInexistente_lanzaExcepcion() {
        when(entradaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> entradaService.eliminarEntrada(99L));
        verify(stockClient, never()).updateStock(any());
        verify(entradaRepository, never()).removeByIdEntrada(any());
    }
}