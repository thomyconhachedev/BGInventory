package bg.inventory.reportes.dto.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReporteConsolidadoResponse {
    private Long idProd;
    private Long idBod;
    private Integer stockActual;
    private Integer totalEntradas;
    private Integer cantidadMovEntradas;
    private Integer totalSalidas;
    private Integer cantidadMovSalidas;

}
