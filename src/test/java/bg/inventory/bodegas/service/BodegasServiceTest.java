package bg.inventory.bodegas.service;

import bg.inventory.bodegas.dto.request.CreateBodegaRequest;
import bg.inventory.bodegas.dto.request.UpdateBodegaRequest;
import bg.inventory.bodegas.dto.response.BodegaResponse;
import bg.inventory.bodegas.exception.BodegaDuplicadaException;
import bg.inventory.bodegas.exception.BodegaNotFoundException;
import bg.inventory.bodegas.model.Bodega;
import bg.inventory.bodegas.repository.IBodegaRepository;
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
@DisplayName("BodegaService - pruebas unitarias")
class BodegaServiceTest {

    @Mock
    private IBodegaRepository bodegaRepository;

    @InjectMocks
    private BodegaService bodegaService;

    private Bodega bodegaExistente;

    @BeforeEach
    void setUp() {
        bodegaExistente = Bodega.builder()
                .idBod(1L)
                .nombreBod("Bodega Central")
                .direccionBod("Av. Siempre Viva 123")
                .capacidadBod("500m2")
                .activo(true)
                .build();
    }

    @Test
    @DisplayName("crearBodega: nombre no existente crea la bodega como activa")
    void crearBodega_nombreNoExiste_creaBodega() {
        // Given
        CreateBodegaRequest request = CreateBodegaRequest.builder()
                .nombreBod("Bodega Central")
                .direccionBod("Av. Siempre Viva 123")
                .capacidadBod("500m2")
                .build();
        when(bodegaRepository.findByNombreBod("Bodega Central")).thenReturn(Optional.empty());
        when(bodegaRepository.save(any(Bodega.class))).thenReturn(bodegaExistente);

        // When
        BodegaResponse response = bodegaService.crearBodega(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isActivo());
        verify(bodegaRepository).save(any(Bodega.class));
    }

    @Test
    @DisplayName("crearBodega: nombre ya registrado lanza BodegaDuplicadaException")
    void crearBodega_nombreDuplicado_lanzaExcepcion() {
        CreateBodegaRequest request = CreateBodegaRequest.builder()
                .nombreBod("Bodega Central")
                .direccionBod("Otra dirección")
                .capacidadBod("200m2")
                .build();
        when(bodegaRepository.findByNombreBod("Bodega Central")).thenReturn(Optional.of(bodegaExistente));

        assertThrows(BodegaDuplicadaException.class, () -> bodegaService.crearBodega(request));
        verify(bodegaRepository, never()).save(any());
    }

    @Test
    @DisplayName("listarBodegas: retorna todas las bodegas registradas")
    void listarBodegas_retornaListadoCompleto() {
        when(bodegaRepository.findAll()).thenReturn(List.of(bodegaExistente));

        List<BodegaResponse> resultado = bodegaService.listarBodegas();

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("listarBodegasActivas: retorna solo las bodegas activas")
    void listarBodegasActivas_retornaSoloActivas() {
        when(bodegaRepository.findAllActive()).thenReturn(List.of(bodegaExistente));

        List<BodegaResponse> resultado = bodegaService.listarBodegasActivas();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).isActivo());
    }

    @Test
    @DisplayName("bodegaPorId: id existente retorna la bodega")
    void bodegaPorId_idExistente_retornaBodega() {
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodegaExistente));

        BodegaResponse response = bodegaService.bodegaPorId(1L);

        assertEquals("Bodega Central", response.getNombreBod());
    }

    @Test
    @DisplayName("bodegaPorId: id inexistente lanza BodegaNotFoundException")
    void bodegaPorId_idInexistente_lanzaExcepcion() {
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BodegaNotFoundException.class, () -> bodegaService.bodegaPorId(99L));
    }

    @Test
    @DisplayName("bodegaPorNombre: nombre existente retorna la bodega")
    void bodegaPorNombre_nombreExistente_retornaBodega() {
        when(bodegaRepository.findBodegaByNombreNative("Bodega Central")).thenReturn(Optional.of(bodegaExistente));

        BodegaResponse response = bodegaService.bodegaPorNombre("Bodega Central");

        assertEquals(1L, response.getIdBod());
    }

    @Test
    @DisplayName("bodegaPorNombre: nombre inexistente lanza BodegaNotFoundException")
    void bodegaPorNombre_nombreInexistente_lanzaExcepcion() {
        when(bodegaRepository.findBodegaByNombreNative("No existe")).thenReturn(Optional.empty());

        assertThrows(BodegaNotFoundException.class, () -> bodegaService.bodegaPorNombre("No existe"));
    }

    @Test
    @DisplayName("actualizarBodega: actualiza únicamente los campos enviados")
    void actualizarBodega_camposParciales_actualizaSoloEnviados() {
        UpdateBodegaRequest request = UpdateBodegaRequest.builder()
                .direccionBod("Nueva dirección 456")
                .build();
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodegaExistente));
        when(bodegaRepository.save(any(Bodega.class))).thenAnswer(inv -> inv.getArgument(0));

        BodegaResponse response = bodegaService.actualizarBodega(1L, request);

        assertEquals("Nueva dirección 456", response.getDireccionBod());
        assertEquals("Bodega Central", response.getNombreBod()); // se mantiene
    }

    @Test
    @DisplayName("actualizarBodega: id inexistente lanza BodegaNotFoundException")
    void actualizarBodega_idInexistente_lanzaExcepcion() {
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BodegaNotFoundException.class,
                () -> bodegaService.actualizarBodega(99L, UpdateBodegaRequest.builder().build()));
    }

    @Test
    @DisplayName("desactivarBodega: bodega activa se desactiva correctamente")
    void desactivarBodega_bodegaActiva_seDesactiva() {
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodegaExistente));

        String resultado = bodegaService.desactivarBodega(1L);

        assertEquals("Bodega desactivada correctamente", resultado);
        assertFalse(bodegaExistente.getActivo());
    }

    @Test
    @DisplayName("desactivarBodega: bodega ya inactiva lanza RuntimeException")
    void desactivarBodega_bodegaYaInactiva_lanzaExcepcion() {
        bodegaExistente.setActivo(false);
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodegaExistente));

        assertThrows(RuntimeException.class, () -> bodegaService.desactivarBodega(1L));
        verify(bodegaRepository, never()).save(any());
    }

    @Test
    @DisplayName("activarBodega: bodega inactiva se activa correctamente")
    void activarBodega_bodegaInactiva_seActiva() {
        bodegaExistente.setActivo(false);
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodegaExistente));

        String resultado = bodegaService.activarBodega(1L);

        assertEquals("Bodega activada correctamente", resultado);
        assertTrue(bodegaExistente.getActivo());
    }

    @Test
    @DisplayName("activarBodega: bodega ya activa lanza RuntimeException")
    void activarBodega_bodegaYaActiva_lanzaExcepcion() {
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodegaExistente));

        assertThrows(RuntimeException.class, () -> bodegaService.activarBodega(1L));
        verify(bodegaRepository, never()).save(any());
    }
}