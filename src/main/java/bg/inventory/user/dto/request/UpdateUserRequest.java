package bg.inventory.user.dto.request;

import bg.inventory.user.model.Role;
import jakarta.validation.constraints.Email;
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
    @Email
    private String email;
    private String password;
    private Role role;
}
