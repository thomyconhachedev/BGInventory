package bg.inventory.bodegas.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBodegaRequest {

    private String nombreBod;
    private String direccionBod;
    private String capacidadBod;
    private Boolean activo;
}
