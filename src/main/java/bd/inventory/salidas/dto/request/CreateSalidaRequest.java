package bd.inventory.salidas.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateSalidaRequest {

    @NotNull
    private Integer cantidadSalida;
    @NotNull
    private Long idProd;
    @NotNull
    private Long idBod;
    @NotNull
    private Long idProv;
}
