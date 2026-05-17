package bd.inventory.salidas.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateSalidaRequest {
    private String fechaSalida;
    private Integer cantidadSalida;
    private Long idProd;
    private Long idBod;
    private Long idProv;
}
