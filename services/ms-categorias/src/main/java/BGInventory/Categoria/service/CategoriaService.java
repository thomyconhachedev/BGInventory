package BGInventory.Categoria.service;


import BGInventory.Categoria.dto.CategoriaRequestDTO;
import BGInventory.Categoria.dto.CategoriaResponseDTO;
import BGInventory.Categoria.model.Categoria;
import BGInventory.Categoria.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    private String construirRuta(Categoria categoria){
        if (categoria.getCategoriaPadre() == null) {
            return categoria.getNombre();
        }
        return construirRuta( categoria.getCategoriaPadre()) + " > "
                +  categoria.getNombre();
    }

    private CategoriaResponseDTO mapToDTO(Categoria categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getCategoriaPadre() != null ? categoria.getCategoriaPadre().getId() : null,
                categoria.getCategoriaPadre() != null ? categoria.getCategoriaPadre().getNombre() : null,
                construirRuta(categoria),
                categoria.getActivo(),
                categoria.getFechaCreacion(),
                categoria.getFechaActualizacion()
        );
    }


    public List<CategoriaResponseDTO> findAll() {
        log.info("Iniciando lista de categorias activas");
        return categoriaRepository.findByActivoTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<CategoriaResponseDTO> obtenerRaices(){
        log.info("Listando categorías raíz");
        return  categoriaRepository.findByCategoriaPadreIsNullAndActivoTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<CategoriaResponseDTO> obtenerPorPadre(Long padreId){
        log.info("Listando subcategorías del padre id={}", padreId);
        categoriaRepository.findById(padreId).orElseThrow(() ->
                new RuntimeException("Categoría padre no encontrada con id: " + padreId));
        return categoriaRepository.findByCategoriaPadreIdAndActivoTrue(padreId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    public List<CategoriaResponseDTO> buscarPorNombre(String nombre){
        log.info("Buscando categorías con nombre que contenga: {}", nombre);
        return categoriaRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public CategoriaResponseDTO buscarPorId(Long id){
        log.info("Buscando categoría con id={}", id);
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id : " + id));
        return  mapToDTO(categoria);
    }

    public CategoriaResponseDTO save(CategoriaRequestDTO DTO) {
        log.info("Creando categoría: {}", DTO.getNombre());

        if (categoriaRepository.existsByNombreIgnoreCase(DTO.getNombre())) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + DTO.getNombre());
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(DTO.getNombre());
        categoria.setDescripcion(DTO.getDescripcion());
        categoria.setActivo(true);

        if (DTO.getCategoriaPadreId() != null) {
            Categoria padre  = categoriaRepository.findById(DTO.getCategoriaPadreId())
                    .orElseThrow(() -> new RuntimeException(
                            "Categoría padre no encontrada con id: " + DTO.getCategoriaPadreId()));
            categoria.setCategoriaPadre(padre);
        }

        Categoria guardada = categoriaRepository.save(categoria);
        log.info("Categoría creada con id={}", guardada.getId());
        return mapToDTO(guardada);
    }

    public CategoriaResponseDTO actualizar(Long id, CategoriaRequestDTO dto) {
        log.info("Actualizando categoría con id={}", id);

        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id));

        boolean nombreCambiado = !existente.getNombre().equalsIgnoreCase(dto.getNombre());
        if (nombreCambiado && categoriaRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + dto.getNombre());
        }

        if (dto.getCategoriaPadreId() != null && dto.getCategoriaPadreId().equals(id)) {
            throw new RuntimeException("Una categoría no puede ser padre de sí misma");
        }

        existente.setNombre(dto.getNombre());
        existente.setDescripcion(dto.getDescripcion());

        if (dto.getCategoriaPadreId() != null) {
            Categoria padre = categoriaRepository.findById(dto.getCategoriaPadreId())
                    .orElseThrow(() -> new RuntimeException(
                            "Categoría padre no encontrada con id: " + dto.getCategoriaPadreId()));
            existente.setCategoriaPadre(padre);
        } else {
            existente.setCategoriaPadre(null);
        }

        log.info("Categoría id={} actualizada", id);
        return mapToDTO(categoriaRepository.save(existente));
    }

    public boolean eliminar(Long id) {
        log.info("Eliminando (soft delete) categoría id={}", id);
        return categoriaRepository.findById(id).map(categoria -> {
            if (categoriaRepository.existsByCategoriaPadreIdAndActivoTrue(id)) {
                throw new RuntimeException("No se puede eliminar: La categoría tiene subcategorías activas");
            }
            categoria.setActivo(false);
            categoriaRepository.save(categoria);
            log.info("Categoria id={} marcada como inactiva", id);
            return true;
        }).orElse(false);
    }

}