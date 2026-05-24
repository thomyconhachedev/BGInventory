package bg.inventory.user.service;

import bg.inventory.user.dto.request.ChangeRoleRequest;
import bg.inventory.user.dto.request.CreateUserRequest;
import bg.inventory.user.dto.request.UpdateUserRequest;
import bg.inventory.user.dto.response.RoleResponse;
import bg.inventory.user.dto.response.UserInternalResponse;
import bg.inventory.user.exception.EmailDuplicadoException;
import bg.inventory.user.exception.UsuarioNotFoundException;
import bg.inventory.user.model.Role;
import bg.inventory.user.dto.response.UserResponse;
import bg.inventory.user.model.Users;
import bg.inventory.user.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor

public class UserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserResponse createUser(CreateUserRequest request){
        log.info("Creando usuario con email: {}", request.getEmail());

        userRepository.findUsersByEmail(request.getEmail()).orElseThrow(() -> {
            log.warn("Usuario con email: {} ya existe.", request.getEmail());
            return new EmailDuplicadoException(request.getEmail());
        });

        Users user = Users.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .role(Role.BODEGUERO)
                .build();

        Users usersaved = userRepository.save(user);

        log.info("Usuario creado correctamente | id: {} | email: {}", usersaved.getId(), usersaved.getEmail());

        return UserResponse.builder()
                .id(usersaved.getId())
                .username(usersaved.getUsername())
                .email(usersaved.getEmail())
                .nombre(usersaved.getNombre())
                .apellido(usersaved.getApellido())
                .role(usersaved.getRole())
                .build();
    }

    public UserResponse getById(Long id){
        log.info("Buscando usuario por id: {}", id);

        Users user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("Usuario no encontrado con id: {}", id);
            return new UsuarioNotFoundException(id);
        });

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .role(user.getRole())
                .build();
    }

    public List<UserResponse> getAllUsers() {
        log.info("Obteniendo listado de todos los usuarios");
        return userRepository.findAll()
                .stream()
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .nombre(user.getNombre())
                        .apellido(user.getApellido())
                        .role(user.getRole())
                        .build())
                .collect(Collectors.toList());
    }
    public UserResponse getByEmail(String email){
        log.info("Buscando usuario por email: {}", email);

        Users user = userRepository.findUsersByEmail(email).orElseThrow(() -> {
            log.warn("Usuario no encontrado con email: {}", email);
            return new RuntimeException("Email no encontrado.");
        });
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .role(user.getRole())
                .build();
    }
    public UserResponse updateUser(Long id, UpdateUserRequest request){
        log.info("Actualizando datos del usuario con id: {}", id);

        Users user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("No se pudo actualizar. Usuario no encontrado | id: {}", id);
            return new UsuarioNotFoundException(id);
        });
        if (request.getNombre() != null)    user.setNombre(request.getNombre());
        if (request.getApellido() != null)  user.setApellido(request.getApellido());
        if (request.getUsername() != null)  user.setUsername(request.getUsername());
        if (request.getEmail() != null)     user.setEmail(request.getEmail());
        if (request.getRole() != null)      user.setRole(request.getRole());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Users userUpdated = userRepository.save(user);

        log.info("Usuario actualizado correctamente | id: {}", userUpdated.getId());

        return UserResponse.builder()
                .id(userUpdated.getId())
                .username(userUpdated.getUsername())
                .email(userUpdated.getEmail())
                .nombre(userUpdated.getNombre())
                .apellido(userUpdated.getApellido())
                .role(userUpdated.getRole())
                .build();

    }

    public RoleResponse changeRole(Long id, ChangeRoleRequest request){
        log.info("Cambiando rol de usuario | id: {}", id);

        Users user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("No se pudo cambiar el rol. Usuario no encontrado | id: {}", id);
            return new UsuarioNotFoundException(id);
        });

        if(request.getRole() != null) user.setRole(request.getRole());

        Users userUpdated = userRepository.save(user);

        log.info("Rol actualizado para el usuario | id: {} | nuevo rol: {}", userUpdated.getId(), userUpdated.getRole());
        return RoleResponse.builder()
                .id(userUpdated.getId())
                .username(userUpdated.getUsername())
                .role(userUpdated.getRole())
                .build();
    }
    public String deleteUser(Long id){
        log.info("Eliminando usuario con id: {}", id);
        Users user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("No se pudo eliminar. Usuario no encontrado | id: {}", id);
            return new UsuarioNotFoundException(id);
        });

        userRepository.deleteById(id);

        log.info("Usuario eliminado correctamente | id: {}", id);

        return "Usuario eliminado exitosamente";
    }

    public UserInternalResponse getByEmailInternal(String email) {
        log.info("Consulta interna de usuario por email: {}", email);

        Users user = userRepository.findUsersByEmail(email).orElseThrow(() -> {
            log.warn("Consulta interna fallida. Usuario no encontrado | email: {}", email);
            return new UsuarioNotFoundException(email);
        });
        return UserInternalResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .rolUsuario(user.getRole().name())
                .passwordHash(user.getPassword())
                .build();
    }
}