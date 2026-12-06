package BGInventory.Productos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ProveedorExternoDTO {

    private Long id;
    private String nombre;
    private String email;
}
