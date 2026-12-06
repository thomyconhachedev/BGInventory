package bg.inventory.bodegas.repository;

import bg.inventory.bodegas.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IBodegaRepository extends JpaRepository<Bodega, Long> {
    @Query(
            value = "SELECT * FROM bodega WHERE LOWER(nombre_bod) = LOWER(:nombre)",
            nativeQuery = true
    )
    Optional<Bodega> findBodegaByNombreNative(@Param("nombre") String nombre);
    @Query(
            value = "SELECT * FROM bodega WHERE activo = true",
            nativeQuery = true
    )
    List<Bodega> findAllActive();

    Optional<Bodega> findByNombreBod(String nombreBod);
}
