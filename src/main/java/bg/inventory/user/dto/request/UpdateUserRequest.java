package bg.inventory.user.dto.request;

import bg.inventory.user.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequest {
    private String nombre;
    private String apellido;
    private String username;
    private String email;
    private String password;
    private Role role;
}
