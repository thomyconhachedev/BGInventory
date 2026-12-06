package BGInventory.Categoria.repository;

import BGInventory.Categoria.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {


    List<Categoria> findByActivoTrue();

    List<Categoria> findByCategoriaPadreIsNullAndActivoTrue();

    List<Categoria> findByCategoriaPadreIdAndActivoTrue(Long categoriaPadreId);

    List<Categoria> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByCategoriaPadreIdAndActivoTrue(Long categoriaPadreId);

}
