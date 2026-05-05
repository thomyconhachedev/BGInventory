package bg.inventory.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserRequest {

    @NotBlank
    private String username;
    @NotBlank
    @Size(min = 8, max = 16)
    private String password;
    @Email
    private String email;
    @NotBlank
    private String nombre;
    @NotBlank
    private String apellido;

}
