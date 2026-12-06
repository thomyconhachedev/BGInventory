package bg.inventory.reportes.dto.reponse;

import bg.inventory.reportes.model.TipoReporte;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReporteResponse {
    private Long idReporte;
    private String fechaReporte;
    private Long idEntrada;
    private Long idSalida;
    private Long idStock;
    private TipoReporte tipoReporte;
}
