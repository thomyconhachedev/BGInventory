package bg.inventory.bodegas.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BodegaResponse {

    private Long idBod;
    private String nombreBod;
    private String direccionBod;
    private String capacidadBod;
    private boolean activo;
}
