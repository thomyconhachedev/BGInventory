package BGInventory.Transferencia.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class TransferenciaRequestDTO {

    @NotNull(message = "El id del producto es obligatorio")
    private Long productoId;

    @NotNull(message = "El id de la bodega origen es obligatorio")
    private Long bodegaOrigenId;

    @NotNull(message = "El id de la bodega destino es obligatorio")
    private Long bodegaDestinoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer cantidad;

    @Size(max = 255, message = "La observacion no puede superar los 255 caracteres")
    private String observacion;
}
