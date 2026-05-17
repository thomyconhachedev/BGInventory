package bd.inventory.salidas.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SalidaResponse {
    private Long idSalida;
    private String fechaSalida;
    private Integer cantidadSalida;
    private Long idProd;
    private Long idBod;
    private Long idProv;
}
