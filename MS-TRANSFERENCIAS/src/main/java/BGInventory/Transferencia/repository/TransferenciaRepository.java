package BGInventory.Transferencia.repository;

import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.model.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {

    List<Transferencia> findByEstado(EstadoTransferencia estado);

    List<Transferencia> findByProductoId(Long productoId);

    List<Transferencia> findByBodegaOrigenId(Long bodegaOrigenId);

    List<Transferencia> findByBodegaDestinoId(Long bodegaDestinoId);
}
