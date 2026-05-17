package bd.inventory.salidas.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "salidas")
public class Salida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_salida")
    private Long idSalida;

    @Column(name = "fecha_salida")
    private String fechaSalida;

    @Column(name = "cantidad_salida")
    private Integer cantidadSalida;

    @Column(name = "id_prod")
    private Long idProd;

    @Column(name = "id_bod")
    private Long idBod;

    @Column(name = "id_prov")
    private Long idProv;
}
