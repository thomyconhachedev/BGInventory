package bg.inventory.reportes.repository;

import bg.inventory.reportes.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IReporteRepository extends JpaRepository<Reporte, Long> {
}
