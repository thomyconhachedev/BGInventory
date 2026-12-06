package BGInventory.Categoria.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class CategoriaResponseDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Long categoriaPadreId;
    private String categoriaPadreNombre;
    private String ruta;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
