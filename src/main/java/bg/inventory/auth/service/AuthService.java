package bg.inventory.auth.service;

import bg.inventory.auth.client.UserClient;
import bg.inventory.auth.dto.response.AuthResponse;
import bg.inventory.auth.dto.request.LoginRequest;
import bg.inventory.auth.dto.request.RegisterRequest;
import bg.inventory.auth.dto.response.UserClientResponse;
import bg.inventory.auth.exception.InvalidCredentialsException;
import bg.inventory.auth.jwt.JwtService;
import bg.inventory.auth.model.TokenAuth;
import bg.inventory.auth.repository.ITokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserClient userClient;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ITokenRepository tokenRepository;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Intento de login para el correo: {}", request.getEmail());
        UserClientResponse user = userClient.getUserByEmail(request.getEmail());

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Login fallido: contraseña incorrecta | email: {}", request.getEmail());
            throw new InvalidCredentialsException();
        }

        log.info("Credenciales válidas para el usuario: {}", user.getUsername());

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRolUsuario());
        claims.put("email", user.getEmail());

        log.info("Generando token para el usuario: {}", user.getUsername());
        String token = jwtService.getToken(claims, user.getEmail());

        log.info("Eliminando tokens activos anteriores del usuario: {}", user.getUsername());
        tokenRepository.deleteByIdUsuario(user.getId());

        log.info("Guardando nuevo token de sesión para el usuario: {}", user.getUsername());
        tokenRepository.save(TokenAuth.builder()
                .token(token)
                .tipoToken("Bearer")
                .fechaExp(LocalDateTime.now().plusDays(1))
                .idUsuario(user.getId())
                .build());

        log.info("Login exitoso para el usuario: {}", user.getUsername());
        return AuthResponse.builder().token(token).build();
    }
    public AuthResponse register(RegisterRequest request) {
        log.info("Iniciando registro de usuario con correo: {}", request.getEmail());
        log.info("Creando usuario en el servicio de usuarios.");
        userClient.createUser(request);

        log.info("Buscando usuario recién creado por correo.");
        UserClientResponse user = userClient.getUserByEmail(request.getEmail());
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRolUsuario());
        claims.put("email", user.getEmail());

        log.info("Generando token JWT para el usuario.");
        String token = jwtService.getToken(claims, user.getEmail());

        log.info("Guardando token de autenticación en la base de datos.");
        tokenRepository.save(TokenAuth.builder()
                .token(token)
                .tipoToken("Bearer")
                .fechaExp(LocalDateTime.now().plusDays(1))
                .idUsuario(user.getId())
                .build());
        log.info("Registro completado correctamente para el usuario: {}", request.getUsername());
        return AuthResponse.builder().token(token).build();
    }
    public UserClientResponse getInfoAcc(String email){
        UserClientResponse user = userClient.getUserByEmail(email);
        return user;
    }
}
