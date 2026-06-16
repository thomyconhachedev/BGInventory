package bg.inventory.user.controller;

import bg.inventory.user.dto.request.ChangeRoleRequest;
import bg.inventory.user.dto.request.CreateUserRequest;
import bg.inventory.user.dto.request.UpdateUserRequest;
import bg.inventory.user.dto.response.RoleResponse;
import bg.inventory.user.dto.response.UserInternalResponse;
import bg.inventory.user.dto.response.UserResponse;
import bg.inventory.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/users")
@RestController
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Documentacion de usuarios, con sus distintos metodos.")
public class UserController{

    private final UserService userService;
    @Value("${internal.api.key}")
    private String internalApiKey;

    // GET MAPPING's
    @Operation(
            summary = "Obtener todos los usuarios",
            description = "Retorna la lista completa de usuarios registrados"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = UserResponse.class)))),
            @ApiResponse(responseCode = "204", description = "No hay usuarios registrados",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @GetMapping()
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }
    @Operation(
            summary = "Obtener usuario por ID",
            description = "Retorna un usuario específico dado su identificador"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @GetMapping("/findById/{id}")
    public ResponseEntity<UserResponse> getById(@Parameter(description = "ID del usuario a buscar", required = true, example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }
    @Operation(
            summary = "Obtener usuario por Email",
            description = "Retorna un usuario específico dado su email"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @GetMapping("/findByEmail/{email}")
    public ResponseEntity<UserResponse> getByEmail(@Parameter(description = "Email del usuario a buscar", required = true, example = "th.martinezb@duocuc.cl") @PathVariable String email){
        return ResponseEntity.ok(userService.getByEmail(email));
    }
    @Operation(
            summary = "Obtener usuario interno por Email",
            description = "Endpoint interno para comunicación entre microservicios. Requiere clave de autenticación interna"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserInternalResponse.class))),
            @ApiResponse(responseCode = "401", description = "Clave interna inválida o ausente",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @GetMapping("/internal/email/{email}")
    public ResponseEntity<UserInternalResponse> getByEmailInternal(
            @Parameter(description = "Email del usuario a buscar", required = true, example = "th.martinezb@duouc.cl")
            @PathVariable String email,
            @Parameter(description = "Clave de autenticación interna entre microservicios", required = true, example = "my-secret-key")
            @RequestHeader("X-Internal-Key") String key) {
        if (!key.equals(internalApiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(userService.getByEmailInternal(email));
    }
    //POST MAPPING 's
    @Operation(
            summary = "Crear usuario",
            description = "Crea un nuevo usuario en el sistema"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "El email ya está registrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Datos del usuario a crear",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CreateUserRequest.class))
    )
    @PostMapping()
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid CreateUserRequest request){
        return ResponseEntity.ok(userService.createUser(request));
    }


    //PATCH MAPPING's
    @Operation(
            summary = "Actualizar usuario",
            description = "Actualiza parcialmente los datos de un usuario existente"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Campos del usuario a actualizar",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UpdateUserRequest.class))
    )
    @PatchMapping("/update/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID del usuario a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody @Valid UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }
    @Operation(
            summary = "Actualizar rol del usuario",
            description = "Actualiza parcialmente el rol de un usuario existente"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RoleResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Campos del usuario a actualizar",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ChangeRoleRequest.class))
    )
    @PatchMapping("/changeRole/{id}")
    public ResponseEntity<RoleResponse> changeRole(
            @Parameter(description = "ID del usuario a cambiar rol", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody @Valid ChangeRoleRequest request) {
        return ResponseEntity.ok(userService.changeRole(id, request));
    }

    //DELETE MAPPING's
    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina permanentemente un usuario del sistema"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario eliminado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content)
    })
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<String> deleteUser(
            @Parameter(description = "ID del usuario a eliminar", required = true, example = "3")
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }
}
