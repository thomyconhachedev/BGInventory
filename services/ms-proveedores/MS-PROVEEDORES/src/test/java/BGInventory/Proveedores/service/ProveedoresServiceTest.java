package BGInventory.Proveedores.service;

import BGInventory.Proveedores.dto.ProveedorRequestDTO;
import BGInventory.Proveedores.dto.ProveedorResponseDTO;
import BGInventory.Proveedores.model.Proveedor;
import BGInventory.Proveedores.repository.ProveedorRepository;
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
@DisplayName("ProveedorService - pruebas unitarias")
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProveedorService proveedorService;

    private Proveedor proveedorExistente;

    @BeforeEach
    void setUp() {
        proveedorExistente = new Proveedor();
        proveedorExistente.setId(1L);
        proveedorExistente.setNombre("Ferretería ACME");
        proveedorExistente.setRut("12345678-9");
        proveedorExistente.setEmail("contacto@acme.cl");
        proveedorExistente.setTelefono("+56912345678");
        proveedorExistente.setDireccion("Av. Industrial 100");
        proveedorExistente.setActivo(true);
    }

    @Test
    @DisplayName("crear: rut y email únicos crea el proveedor correctamente")
    void crear_rutYEmailUnicos_creaProveedor() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Ferretería ACME", "12345678-9", "contacto@acme.cl", "+56912345678", "Av. Industrial 100");
        when(proveedorRepository.existsByRut("12345678-9")).thenReturn(false);
        when(proveedorRepository.existsByEmail("contacto@acme.cl")).thenReturn(false);
        when(proveedorRepository.save(any(Proveedor.class))).thenReturn(proveedorExistente);

        ProveedorResponseDTO response = proveedorService.crear(request);

        assertNotNull(response);
        assertEquals("12345678-9", response.getRut());
        verify(proveedorRepository).save(any(Proveedor.class));
    }

    @Test
    @DisplayName("crear: rut ya registrado lanza RuntimeException y no consulta email")
    void crear_rutDuplicado_lanzaExcepcion() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Otra Empresa", "12345678-9", "otro@correo.cl", "+56900000000", "Otra dirección");
        when(proveedorRepository.existsByRut("12345678-9")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> proveedorService.crear(request));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear: email ya registrado lanza RuntimeException")
    void crear_emailDuplicado_lanzaExcepcion() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Otra Empresa", "98765432-1", "contacto@acme.cl", "+56900000000", "Otra dirección");
        when(proveedorRepository.existsByRut("98765432-1")).thenReturn(false);
        when(proveedorRepository.existsByEmail("contacto@acme.cl")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> proveedorService.crear(request));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerProveedorPorId: id existente retorna el proveedor")
    void obtenerProveedorPorId_idExistente_retornaProveedor() {
        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistente));

        ProveedorResponseDTO response = proveedorService.obtenerProveedorPorId(1L);

        assertEquals("Ferretería ACME", response.getNombre());
    }

    @Test
    @DisplayName("obtenerProveedorPorId: id inexistente lanza RuntimeException")
    void obtenerProveedorPorId_idInexistente_lanzaExcepcion() {
        when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> proveedorService.obtenerProveedorPorId(99L));
    }

    @Test
    @DisplayName("obtenerPorRut: rut existente retorna el proveedor")
    void obtenerPorRut_rutExistente_retornaProveedor() {
        when(proveedorRepository.findByRutAndActivoTrue("12345678-9")).thenReturn(Optional.of(proveedorExistente));

        ProveedorResponseDTO response = proveedorService.obtenerPorRut("12345678-9");

        assertEquals(1L, response.getId());
    }

    @Test
    @DisplayName("actualizar: mismo rut y email no valida duplicado contra sí mismo")
    void actualizar_mismoRutYEmail_noLanzaExcepcion() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Ferretería ACME 2.0", "12345678-9", "contacto@acme.cl", "+56911111111", "Nueva dirección");
        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistente));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(inv -> inv.getArgument(0));

        ProveedorResponseDTO response = proveedorService.actualizar(1L, request);

        assertEquals("Ferretería ACME 2.0", response.getNombre());
        verify(proveedorRepository, never()).existsByRut(any());
    }

    @Test
    @DisplayName("actualizar: cambia el rut a uno ya usado por otro proveedor lanza RuntimeException")
    void actualizar_rutCambiadoYaExistente_lanzaExcepcion() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "Ferretería ACME", "98765432-1", "contacto@acme.cl", "+56911111111", "Nueva dirección");
        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistente));
        when(proveedorRepository.existsByRut("98765432-1")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> proveedorService.actualizar(1L, request));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: marca el proveedor como inactivo")
    void eliminar_idExistente_marcaComoInactivo() {
        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistente));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(inv -> inv.getArgument(0));

        proveedorService.eliminar(1L);

        assertFalse(proveedorExistente.getActivo());
    }

    @Test
    @DisplayName("eliminar: id inexistente lanza RuntimeException")
    void eliminar_idInexistente_lanzaExcepcion() {
        when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> proveedorService.eliminar(99L));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    @DisplayName("buscarPorNombre: retorna coincidencias parciales activas")
    void buscarPorNombre_coincidenciaParcial_retornaListado() {
        when(proveedorRepository.findByNombreContainingIgnoreCaseAndActivoTrue("acme"))
                .thenReturn(List.of(proveedorExistente));

        List<ProveedorResponseDTO> resultado = proveedorService.buscarPorNombre("acme");

        assertEquals(1, resultado.size());
    }
}
