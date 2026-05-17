package bg.inventory.reportes.dto.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReporteStockResponse {

    private Long idProd;
    private Long idBod;
    private Long cantidad;
}
