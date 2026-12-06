package BGInventory.Productos.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaExternaDTO {

    private Long id;
    private String nombre;
    private String ruta;
}
