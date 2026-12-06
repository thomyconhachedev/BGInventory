package bd.inventory.entradas.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StockClientResponse {

    private Long id;
    private int cantidad;
    private Long idProd;
    private Long idBod;
}
