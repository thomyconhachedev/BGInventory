package bg.inventory.auth.controller;

import bg.inventory.auth.dto.request.LoginRequest;
import bg.inventory.auth.dto.request.RegisterRequest;
import bg.inventory.auth.dto.response.AuthResponse;
import bg.inventory.auth.dto.response.UserClientResponse;
import bg.inventory.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "Autenticación y gestión de cuenta de usuario")
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ─── POST ───────────────────────────────────────────────────────────────

    @Operation(
            summary = "Iniciar sesión",
            description = "Autentica las credenciales del usuario y retorna un token JWT para usar en endpoints protegidos"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login exitoso, token JWT generado",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Credenciales con formato inválido", content = @Content),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(
            summary = "Registrar usuario",
            description = "Crea una nueva cuenta de usuario en el sistema y retorna un token JWT para autenticación inmediata"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario registrado exitosamente, token JWT generado",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de registro inválidos o incompletos", content = @Content),
            @ApiResponse(responseCode = "409", description = "El email ya se encuentra registrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    // ─── GET ────────────────────────────────────────────────────────────────

    @Operation(
            summary = "Obtener información de cuenta",
            description = "Retorna los datos del usuario autenticado. Requiere token JWT válido en el header Authorization"
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Información de cuenta obtenida exitosamente",
                    content = @Content(schema = @Schema(implementation = UserClientResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o expirado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<UserClientResponse> getInfoAcc(HttpServletRequest request) {
        String email = (String) request.getAttribute("authenticatedEmail");
        return ResponseEntity.ok(authService.getInfoAcc(email));
    }
}