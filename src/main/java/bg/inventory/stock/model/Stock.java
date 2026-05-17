package bg.inventory.stock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "stock", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id_prod", "id_bod"}
        )
})
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @NotNull
    @Column(name = "cantidad")
    private int cantidad;
    @NotNull
    @Column(name = "id_prod")
    private Long idProd;
    @NotNull
    @Column(name = "id_bod")
    private Long idBod;
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
