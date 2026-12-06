package bd.inventory.entradas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "entradas")
public class Entrada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEntrada")
    private Long idEntrada;

    @Column(name = "fecha_entrada")
    private String fechaEntrada;

    @Column(name = "cantidad_entrada")
    @Positive
    private Integer cantidadEntrada;

    @Column(name = "id_prod")
    private Long idProd;

    @Column(name = "id_bod")
    private Long idBod;

    @Column(name = "id_prov")
    private Long idProv;

}
