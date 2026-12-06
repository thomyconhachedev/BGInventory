package BGInventory.Transferencia.dto;

import BGInventory.Transferencia.model.EstadoTransferencia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class TransferenciaResponseDTO {

    private Long id;
    private Long productoId;
    private String productoNombre;
    private Long bodegaOrigenId;
    private Long bodegaDestinoId;
    private Integer cantidad;
    private EstadoTransferencia estado;
    private String observacion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
