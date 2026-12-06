package bd.inventory.entradas.repository;

import bd.inventory.entradas.model.Entrada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IEntradaRepository extends JpaRepository<Entrada, Long> {



    List<Entrada> findAllByIdProd(Long idProd);

    List<Entrada> findAllByIdBod(Long idBod);

    List<Entrada> findAllByIdProv(Long idProv);

    void removeByIdEntrada(Long idEntrada);

    Optional<Entrada> findByIdEntrada(Long idEntrada);
}