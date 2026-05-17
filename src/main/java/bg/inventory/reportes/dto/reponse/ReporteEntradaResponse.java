package bg.inventory.reportes.dto.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReporteEntradaResponse {

    private Long idEntrada;
    private String fechaEntrada;
    private Integer cantidadEntrada;
    private Long idProd;
    private Long idBod;
    private Long idProv;
}
