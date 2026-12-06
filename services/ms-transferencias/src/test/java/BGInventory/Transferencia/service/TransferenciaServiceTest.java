package BGInventory.Transferencia.service;

import BGInventory.Transferencia.dto.ProductoExternoDTO;
import BGInventory.Transferencia.dto.TransferenciaRequestDTO;
import BGInventory.Transferencia.dto.TransferenciaResponseDTO;
import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.model.Transferencia;
import BGInventory.Transferencia.repository.TransferenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransferenciaService - pruebas unitarias")
class TransferenciaServiceTest {

    @Mock
    private TransferenciaRepository transferenciaRepository;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private TransferenciaService transferenciaService;

    private Transferencia transferenciaPendiente;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(transferenciaService, "msProductosUrl", "http://localhost:8084");
        ReflectionTestUtils.setField(transferenciaService, "msBodegasURL", "http://localhost:8086");
        ReflectionTestUtils.setField(transferenciaService, "internalApiKey", "test-key");

        transferenciaPendiente = new Transferencia();
        transferenciaPendiente.setId(1L);
        transferenciaPendiente.setProductoId(10L);
        transferenciaPendiente.setBodegaOrigenId(1L);
        transferenciaPendiente.setBodegaDestinoId(2L);
        transferenciaPendiente.setCantidad(5);
        transferenciaPendiente.setEstado(EstadoTransferencia.PENDIENTE);
    }

    @SuppressWarnings("unchecked")
    private void mockWebClientFlujoCompletoOk(ProductoExternoDTO producto) {
        // Usamos lenient() para que Mockito no se queje si algún flujo no consume toda la cadena
        Mockito.lenient().doReturn(requestHeadersUriSpec).when(webClient).get();
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString());
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString(), any(Object[].class));
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersSpec).header(anyString(), anyString());
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersSpec).headers(any());
        Mockito.lenient().doReturn(responseSpec).when(requestHeadersSpec).retrieve();

        // Estructura de respuestas consecutivas:
        // 1ra llamada: Producto, 2da llamada: Bodega Origen, 3ra llamada: Bodega Destino
        // Usamos un Object genérico (como un mapa vacío o un objeto simulado cualquiera) para las bodegas
        java.util.Map<String, Object> bodegaMock = java.util.Map.of("id", 1L, "nombre", "Bodega Test");

        Mockito.lenient().doReturn(Mono.just(producto)) // ms-productos
                .doReturn(Mono.just(bodegaMock))        // ms-bodegas (origen)
                .doReturn(Mono.just(bodegaMock))        // ms-bodegas (destino)
                .when(responseSpec).bodyToMono(any(Class.class));
    }

    @SuppressWarnings("unchecked")
    private void mockWebClientProductoError() {
        Mockito.lenient().doReturn(requestHeadersUriSpec).when(webClient).get();
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString());
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString(), any(Object[].class));
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersSpec).header(anyString(), anyString());
        Mockito.lenient().doReturn(requestHeadersSpec).when(requestHeadersSpec).headers(any());
        Mockito.lenient().doReturn(responseSpec).when(requestHeadersSpec).retrieve();

        Mockito.lenient().doThrow(new RuntimeException("ms-productos no disponible"))
                .when(responseSpec).bodyToMono(any(Class.class));
    }

    @Test
    @DisplayName("crear: bodega origen y destino distintas, producto válido, crea transferencia en estado PENDIENTE")
    void crear_datosValidos_creaTransferenciaPendiente() {
        // Given
        TransferenciaRequestDTO request = new TransferenciaRequestDTO(10L, 1L, 2L, 5, "Reposición");
        ProductoExternoDTO producto = new ProductoExternoDTO(10L, "Taladro", "desc");

        mockWebClientFlujoCompletoOk(producto);
        when(transferenciaRepository.save(any(Transferencia.class))).thenReturn(transferenciaPendiente);

        // When
        TransferenciaResponseDTO response = transferenciaService.crear(request);

        // Then
        assertNotNull(response);
        assertEquals(EstadoTransferencia.PENDIENTE, response.getEstado());
        verify(transferenciaRepository).save(any(Transferencia.class));
    }

    @Test
    @DisplayName("crear: bodega origen igual a destino lanza RuntimeException sin consultar servicios externos")
    void crear_bodegaOrigenIgualDestino_lanzaExcepcion() {
        TransferenciaRequestDTO request = new TransferenciaRequestDTO(10L, 1L, 1L, 5, "Reposición");

        assertThrows(RuntimeException.class, () -> transferenciaService.crear(request));
        verify(transferenciaRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear: producto inexistente en ms-productos lanza RuntimeException")
    void crear_productoInexistente_lanzaExcepcion() {
        TransferenciaRequestDTO request = new TransferenciaRequestDTO(999L, 1L, 2L, 5, "Reposición");

        mockWebClientProductoError();

        assertThrows(RuntimeException.class, () -> transferenciaService.crear(request));
        verify(transferenciaRepository, never()).save(any());
    }

    @Test
    @DisplayName("completar: transferencia PENDIENTE pasa a COMPLETADA")
    void completar_transferenciaPendiente_pasaACompletada() {
        when(transferenciaRepository.findById(1L)).thenReturn(Optional.of(transferenciaPendiente));
        when(transferenciaRepository.save(any(Transferencia.class))).thenAnswer(inv -> inv.getArgument(0));

        TransferenciaResponseDTO response = transferenciaService.completar(1L);

        assertEquals(EstadoTransferencia.COMPLETADA, response.getEstado());
    }

    @Test
    @DisplayName("completar: transferencia ya COMPLETADA lanza RuntimeException")
    void completar_transferenciaYaCompletada_lanzaExcepcion() {
        transferenciaPendiente.setEstado(EstadoTransferencia.COMPLETADA);
        when(transferenciaRepository.findById(1L)).thenReturn(Optional.of(transferenciaPendiente));

        assertThrows(RuntimeException.class, () -> transferenciaService.completar(1L));
        verify(transferenciaRepository, never()).save(any());
    }

    @Test
    @DisplayName("completar: transferencia CANCELADA no puede completarse")
    void completar_transferenciaCancelada_lanzaExcepcion() {
        transferenciaPendiente.setEstado(EstadoTransferencia.CANCELADA);
        when(transferenciaRepository.findById(1L)).thenReturn(Optional.of(transferenciaPendiente));

        assertThrows(RuntimeException.class, () -> transferenciaService.completar(1L));
    }

    @Test
    @DisplayName("cancelar: transferencia PENDIENTE pasa a CANCELADA")
    void cancelar_transferenciaPendiente_pasaACancelada() {
        when(transferenciaRepository.findById(1L)).thenReturn(Optional.of(transferenciaPendiente));
        when(transferenciaRepository.save(any(Transferencia.class))).thenAnswer(inv -> inv.getArgument(0));

        TransferenciaResponseDTO response = transferenciaService.cancelar(1L);

        assertEquals(EstadoTransferencia.CANCELADA, response.getEstado());
    }

    @Test
    @DisplayName("cancelar: transferencia ya CANCELADA lanza RuntimeException")
    void cancelar_transferenciaYaCancelada_lanzaExcepcion() {
        transferenciaPendiente.setEstado(EstadoTransferencia.CANCELADA);
        when(transferenciaRepository.findById(1L)).thenReturn(Optional.of(transferenciaPendiente));

        assertThrows(RuntimeException.class, () -> transferenciaService.cancelar(1L));
        verify(transferenciaRepository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerPorId: id inexistente lanza RuntimeException")
    void obtenerPorId_idInexistente_lanzaExcepcion() {
        when(transferenciaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> transferenciaService.obtenerPorId(99L));
    }
}