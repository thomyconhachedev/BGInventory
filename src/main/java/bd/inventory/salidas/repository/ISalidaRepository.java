package bd.inventory.salidas.repository;

import bd.inventory.salidas.model.Salida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ISalidaRepository extends JpaRepository<Salida, Long> {
    List<Salida> findAllByIdProd(Long idProd);
    List<Salida> findAllByIdBod(Long idBod);
    List<Salida> findAllByIdProv(Long idProv);
    void removeByIdSalida(Long id);
    Optional<Salida> findByIdSalida(Long id);
}
