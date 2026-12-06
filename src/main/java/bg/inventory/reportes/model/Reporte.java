package bg.inventory.reportes.model;

import  jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "reportes")
public class Reporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte")
    private Long idReporte;
    @Column(name = "fecha_reporte")
    private String fechaReporte;
    @Column(name = "id_entrada")
    private Long idEntrada;
    @Column(name = "id_salida")
    private Long idSalida;
    @Column(name = "id_stock")
    private Long idStock;
    @ManyToOne
    @JoinColumn(name = "id_tipo")
    private TipoReporte tipoReporte;
}
