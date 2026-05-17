package bd.inventory.entradas.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateEntradaRequest {
    @NotNull
    @Positive
    private Integer cantidadEntrada;
    @NotNull
    private Long idProd;
    @NotNull
    private Long idBod;
    @NotNull
    private Long idProv;
}
