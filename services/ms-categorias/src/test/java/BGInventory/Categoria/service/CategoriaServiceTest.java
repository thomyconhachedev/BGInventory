package BGInventory.Categoria.service;

import BGInventory.Categoria.dto.CategoriaRequestDTO;
import BGInventory.Categoria.dto.CategoriaResponseDTO;
import BGInventory.Categoria.model.Categoria;
import BGInventory.Categoria.repository.CategoriaRepository;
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
@DisplayName("CategoriaService - pruebas unitarias")
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria categoriaPadre;
    private Categoria categoriaHija;

    @BeforeEach
    void setUp() {
        categoriaPadre = new Categoria();
        categoriaPadre.setId(1L);
        categoriaPadre.setNombre("Herramientas");
        categoriaPadre.setActivo(true);

        categoriaHija = new Categoria();
        categoriaHija.setId(2L);
        categoriaHija.setNombre("Eléctricas");
        categoriaHija.setCategoriaPadre(categoriaPadre);
        categoriaHija.setActivo(true);
    }

    @Test
    @DisplayName("buscarPorId: categoría con padre construye la ruta jerárquica completa")
    void buscarPorId_categoriaConPadre_construyeRutaJerarquica() {
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoriaHija));

        CategoriaResponseDTO response = categoriaService.buscarPorId(2L);

        assertEquals("Herramientas > Eléctricas", response.getRuta());
        assertEquals(1L, response.getCategoriaPadreId());
    }

    @Test
    @DisplayName("buscarPorId: categoría raíz construye la ruta usando solo su nombre")
    void buscarPorId_categoriaRaiz_rutaEsSoloElNombre() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaPadre));

        CategoriaResponseDTO response = categoriaService.buscarPorId(1L);

        assertEquals("Herramientas", response.getRuta());
        assertNull(response.getCategoriaPadreId());
    }

    @Test
    @DisplayName("buscarPorId: id inexistente lanza RuntimeException")
    void buscarPorId_idInexistente_lanzaExcepcion() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> categoriaService.buscarPorId(99L));
    }

    @Test
    @DisplayName("save: nombre único sin padre crea la categoría correctamente")
    void save_nombreUnicoSinPadre_creaCategoria() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("Herramientas", "desc", null);
        when(categoriaRepository.existsByNombreIgnoreCase("Herramientas")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(categoriaPadre);

        CategoriaResponseDTO response = categoriaService.save(request);

        assertEquals("Herramientas", response.getNombre());
        verify(categoriaRepository).save(any(Categoria.class));
    }

    @Test
    @DisplayName("save: nombre duplicado lanza RuntimeException")
    void save_nombreDuplicado_lanzaExcepcion() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("Herramientas", "desc", null);
        when(categoriaRepository.existsByNombreIgnoreCase("Herramientas")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> categoriaService.save(request));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("save: con categoría padre inexistente lanza RuntimeException")
    void save_categoriaPadreInexistente_lanzaExcepcion() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("Eléctricas", "desc", 999L);
        when(categoriaRepository.existsByNombreIgnoreCase("Eléctricas")).thenReturn(false);
        when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> categoriaService.save(request));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: no permite que la categoría sea padre de sí misma")
    void actualizar_padreEsSiMisma_lanzaExcepcion() {
        CategoriaRequestDTO request = new CategoriaRequestDTO("Herramientas", "desc", 1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaPadre));

        assertThrows(RuntimeException.class, () -> categoriaService.actualizar(1L, request));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: categoría sin subcategorías activas se desactiva correctamente")
    void eliminar_sinSubcategoriasActivas_desactivaCategoria() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaPadre));
        when(categoriaRepository.existsByCategoriaPadreIdAndActivoTrue(1L)).thenReturn(false);

        boolean resultado = categoriaService.eliminar(1L);

        assertTrue(resultado);
        assertFalse(categoriaPadre.getActivo());
    }

    @Test
    @DisplayName("eliminar: categoría con subcategorías activas lanza RuntimeException")
    void eliminar_conSubcategoriasActivas_lanzaExcepcion() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaPadre));
        when(categoriaRepository.existsByCategoriaPadreIdAndActivoTrue(1L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> categoriaService.eliminar(1L));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: id inexistente retorna false")
    void eliminar_idInexistente_retornaFalse() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        boolean resultado = categoriaService.eliminar(99L);

        assertFalse(resultado);
    }

    @Test
    @DisplayName("obtenerRaices: retorna solo las categorías sin padre")
    void obtenerRaices_retornaSoloCategoriasRaiz() {
        when(categoriaRepository.findByCategoriaPadreIsNullAndActivoTrue()).thenReturn(List.of(categoriaPadre));

        List<CategoriaResponseDTO> resultado = categoriaService.obtenerRaices();

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("obtenerPorPadre: padre existente retorna sus subcategorías")
    void obtenerPorPadre_padreExistente_retornaSubcategorias() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaPadre));
        when(categoriaRepository.findByCategoriaPadreIdAndActivoTrue(1L)).thenReturn(List.of(categoriaHija));

        List<CategoriaResponseDTO> resultado = categoriaService.obtenerPorPadre(1L);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("obtenerPorPadre: padre inexistente lanza RuntimeException")
    void obtenerPorPadre_padreInexistente_lanzaExcepcion() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> categoriaService.obtenerPorPadre(99L));
    }
}