package bd.inventory.salidas.dto.request;

import jakarta.validation.constraints.Negative;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateStockRequest {
    @NotNull
    private Long idProd;
    @NotNull
    private Long idBod;
    @NotNull
    @Negative
    private Integer delta;
}