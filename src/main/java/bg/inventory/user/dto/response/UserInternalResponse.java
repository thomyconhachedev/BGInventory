package bg.inventory.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInternalResponse {
    private Long id;
    private String username;
    private String email;
    private String nombre;
    private String apellido;
    private String rolUsuario;
    private String passwordHash;
}