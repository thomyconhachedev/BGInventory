package bg.inventory.bodegas.model;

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
@Table(name = "bodega", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"nombre_bod"})
})
public class Bodega {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idBod")
    private Long idBod;
    @NotNull
    @Column(name = "nombre_bod")
    private String nombreBod;
    @NotNull
    @Column(name = "direccion_bod")
    private String direccionBod;
    @NotNull
    @Column(name = "capacidad_bod")
    private String capacidadBod;
    @Column(name = "activo")
    private Boolean activo = true;
}
