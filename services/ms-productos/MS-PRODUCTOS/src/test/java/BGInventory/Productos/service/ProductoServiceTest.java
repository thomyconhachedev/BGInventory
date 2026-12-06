package BGInventory.Productos.service;

import BGInventory.Productos.dto.CategoriaExternaDTO;
import BGInventory.Productos.dto.ProductoRequestDTO;
import BGInventory.Productos.dto.ProductoResponseDTO;
import BGInventory.Productos.dto.ProveedorExternoDTO;
import BGInventory.Productos.model.Producto;
import BGInventory.Productos.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private WebClient webClient;

    // Mocks de la cadena fluida de WebClient
    @Mock
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private ProductoService productoService;

    private Producto producto;
    private ProductoRequestDTO requestDTO;
    private CategoriaExternaDTO categoriaDTO;
    private ProveedorExternoDTO proveedorDTO;

    @BeforeEach
    void setUp() {
        // Inyectar valores de @Value con ReflectionTestUtils
        ReflectionTestUtils.setField(productoService, "msCategoriasUrl", "http://ms-categorias:8081");
        ReflectionTestUtils.setField(productoService, "msProveedoresUrl", "http://ms-proveedores:8082");
        ReflectionTestUtils.setField(productoService, "internalApiKey", "test-key-123");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Laptop HP Pavilion");
        producto.setDescripcion("Laptop de alta gama");
        producto.setPrecio(new BigDecimal("799990.00"));
        producto.setStock(15);
        producto.setCategoriaId(1L);
        producto.setProveedorId(1L);
        producto.setActivo(true);
        producto.setFechaCreacion(LocalDateTime.now());
        producto.setFechaActualizacion(LocalDateTime.now());

        requestDTO = new ProductoRequestDTO(
                "Laptop HP Pavilion",
                "Laptop de alta gama",
                new BigDecimal("799990.00"),
                15,
                1L,
                1L
        );

        categoriaDTO = new CategoriaExternaDTO(1L, "Computadores", "Electrónica > Computadores");
        proveedorDTO = new ProveedorExternoDTO(1L, "TechSupplies SpA", "contacto@techsupplies.cl");
    }

    // =========================================================
    // Helpers para mockear WebClient
    // =========================================================

    @SuppressWarnings("unchecked")
    private void mockWebClientCategoria(Object respuesta) {
        doReturn(requestHeadersUriSpec).when(webClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString());
        doReturn(requestHeadersSpec).when(requestHeadersSpec).header(anyString(), anyString());
        doReturn(responseSpec).when(requestHeadersSpec).retrieve();
        doReturn(Mono.just(respuesta)).when(responseSpec).bodyToMono(CategoriaExternaDTO.class);
    }

    @SuppressWarnings("unchecked")
    private void mockWebClientCategoriaYProveedor() {
        doReturn(requestHeadersUriSpec).when(webClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString());
        doReturn(requestHeadersSpec).when(requestHeadersSpec).header(anyString(), anyString());
        doReturn(responseSpec).when(requestHeadersSpec).retrieve();

        doReturn(Mono.just(categoriaDTO))
                .doReturn(Mono.just(proveedorDTO))
                .when(responseSpec).bodyToMono(any(Class.class));
    }



    @Test
    @DisplayName("obtenerTodos - Retorna lista de productos activos")
    void obtenerTodos_debeRetornarListaDeProductos() {
        // Given
        when(productoRepository.findByActivoTrue()).thenReturn(List.of(producto));

        // When
        List<ProductoResponseDTO> resultado = productoService.obtenerTodos();

        // Then
        assertThat(resultado).isNotNull().hasSize(1);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Laptop HP Pavilion");
        verify(productoRepository).findByActivoTrue();
    }

    @Test
    @DisplayName("obtenerTodos - Retorna lista vacía si no hay productos activos")
    void obtenerTodos_debeRetornarListaVacia_cuandoNoHayProductos() {

        when(productoRepository.findByActivoTrue()).thenReturn(List.of());

        List<ProductoResponseDTO> resultado = productoService.obtenerTodos();

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("obtenerPorId - Retorna producto existente")
    void obtenerPorId_debeRetornarProducto_cuandoExiste() {

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));


        ProductoResponseDTO resultado = productoService.obtenerPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getPrecio()).isEqualByComparingTo(new BigDecimal("799990.00"));
    }

    @Test
    @DisplayName("obtenerPorId - Lanza excepción si producto no existe")
    void obtenerPorId_debeLanzarExcepcion_cuandoNoExiste() {
        // Given
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.obtenerPorId(99L));
        assertThat(ex.getMessage()).contains("Producto no encontrado con id:");
    }

    @Test
    @DisplayName("obtenerPorCategoria - Retorna productos de una categoría")
    void obtenerPorCategoria_debeRetornarProductosDeLaCategoria() {
        // Given
        when(productoRepository.findByCategoriaIdAndActivoTrue(1L)).thenReturn(List.of(producto));

        // When
        List<ProductoResponseDTO> resultado = productoService.obtenerPorCategoria(1L);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCategoriaId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("obtenerPorProveedor - Retorna productos de un proveedor")
    void obtenerPorProveedor_debeRetornarProductosDelProveedor() {
        // Given
        when(productoRepository.findByProveedorIdAndActivoTrue(1L)).thenReturn(List.of(producto));

        // When
        List<ProductoResponseDTO> resultado = productoService.obtenerPorProveedor(1L);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getProveedorId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("buscarPorNombre - Retorna productos que coinciden con el nombre")
    void buscarPorNombre_debeRetornarCoincidencias() {
        // Given
        when(productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue("laptop"))
                .thenReturn(List.of(producto));

        // When
        List<ProductoResponseDTO> resultado = productoService.buscarPorNombre("laptop");

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNombre()).containsIgnoringCase("laptop");
    }

    @Test
    @DisplayName("crear - Crea producto correctamente con datos válidos")
    void crear_debeCrearProducto_cuandoDatosValidos() {
        // Given
        when(productoRepository.existsByNombreIgnoreCase("Laptop HP Pavilion")).thenReturn(false);
        mockWebClientCategoriaYProveedor();
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        // When
        ProductoResponseDTO resultado = productoService.crear(requestDTO);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Laptop HP Pavilion");
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    @DisplayName("crear - Lanza excepción si nombre ya existe")
    void crear_debeLanzarExcepcion_cuandoNombreYaExiste() {
        // Given
        when(productoRepository.existsByNombreIgnoreCase("Laptop HP Pavilion")).thenReturn(true);

        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.crear(requestDTO));
        assertThat(ex.getMessage()).contains("Ya existe un producto con el nombre: Laptop HP Pavilion");
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear - Lanza excepción si ms-categorias no responde")
    @SuppressWarnings("unchecked")
    void crear_debeLanzarExcepcion_cuandoCategoriasNoDisponible() {
        // Given
        when(productoRepository.existsByNombreIgnoreCase("Laptop HP Pavilion")).thenReturn(false);

        doReturn(requestHeadersUriSpec).when(webClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString());
        doReturn(requestHeadersSpec).when(requestHeadersSpec).header(anyString(), anyString());
        doReturn(responseSpec).when(requestHeadersSpec).retrieve();
        doThrow(WebClientResponseException.NotFound.class)
                .when(responseSpec).bodyToMono(CategoriaExternaDTO.class);

        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.crear(requestDTO));
        assertThat(ex.getMessage()).contains("Categoría no encontrada con id: 1");
    }

    @Test
    @DisplayName("actualizar - Lanza excepción si producto no existe")
    void actualizar_debeLanzarExcepcion_cuandoProductoNoExiste() {
        // Given
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.actualizar(requestDTO, 99L));
        assertThat(ex.getMessage()).contains("Producto no encontrado con id: 99");
    }

    @Test
    @DisplayName("actualizar - Lanza excepción si nuevo nombre ya está en uso")
    void actualizar_debeLanzarExcepcion_cuandoNuevoNombreYaExiste() {
        // Given
        ProductoRequestDTO dtoNombreDistinto = new ProductoRequestDTO(
                "Monitor Samsung", "Monitor 4K", new BigDecimal("299990"), 5, 1L, 1L
        );
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.existsByNombreIgnoreCase("Monitor Samsung")).thenReturn(true);

        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.actualizar(dtoNombreDistinto, 1L));
        assertThat(ex.getMessage()).contains("Ya existe un producto con el nombre: Monitor Samsung");
    }

    @Test
    @DisplayName("eliminar - Realiza soft delete correctamente")
    void eliminar_debeMarcarComoInactivo_cuandoProductoExiste() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        // When
        productoService.eliminar(1L);

        // Then
        assertFalse(producto.getActivo());
        verify(productoRepository).save(producto);
    }

    @Test
    @DisplayName("eliminar - Lanza excepción si producto no existe")
    void eliminar_debeLanzarExcepcion_cuandoProductoNoExiste() {
        // Given
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productoService.eliminar(99L));
        assertThat(ex.getMessage()).contains("Producto no encontrado con id: 99");
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear - Producto con stock 0 se crea correctamente")
    void crear_debeCrearProducto_conStockCero() {
        // Given
        ProductoRequestDTO dtoStockCero = new ProductoRequestDTO(
                "Teclado Mecánico", "Teclado RGB", new BigDecimal("59990"), 0, 1L, 1L
        );
        Producto productoStockCero = new Producto();
        productoStockCero.setId(2L);
        productoStockCero.setNombre("Teclado Mecánico");
        productoStockCero.setStock(0);
        productoStockCero.setPrecio(new BigDecimal("59990"));
        productoStockCero.setCategoriaId(1L);
        productoStockCero.setProveedorId(1L);
        productoStockCero.setActivo(true);

        when(productoRepository.existsByNombreIgnoreCase("Teclado Mecánico")).thenReturn(false);
        mockWebClientCategoriaYProveedor();
        when(productoRepository.save(any(Producto.class))).thenReturn(productoStockCero);

        // When
        ProductoResponseDTO resultado = productoService.crear(dtoStockCero);

        // Then
        assertThat(resultado.getStock()).isEqualTo(0);
    }
}