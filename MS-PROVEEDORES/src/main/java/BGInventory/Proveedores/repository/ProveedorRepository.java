package BGInventory.Proveedores.repository;

import BGInventory.Proveedores.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findByActivoTrue();

    List<Proveedor> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    Optional<Proveedor> findByRutAndActivoTrue(String rut);

    boolean existsByRut(String rut);

    boolean existsByEmail(String email);

}
