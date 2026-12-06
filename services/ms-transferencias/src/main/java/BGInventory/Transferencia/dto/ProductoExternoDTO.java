package BGInventory.Transferencia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ProductoExternoDTO {

    private Long id;
    private String nombre;
    private String descripcion;
}
