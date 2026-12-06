package bg.inventory.reportes.repository;

import bg.inventory.reportes.model.TipoReporte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ITipoReporteRepository extends JpaRepository<TipoReporte, Long> {
    Optional<TipoReporte> findByNombreTipo(String nombreTipo);
}