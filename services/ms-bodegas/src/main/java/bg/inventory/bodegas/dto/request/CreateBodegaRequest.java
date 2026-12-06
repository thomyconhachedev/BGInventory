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
public class CreateBodegaRequest {
    @NotNull
    private String nombreBod;
    @NotNull
    private String direccionBod;
    @NotNull
    private String capacidadBod;
}
