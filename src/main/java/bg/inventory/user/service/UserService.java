package bg.inventory.user.service;

import bg.inventory.user.dto.request.ChangeRoleRequest;
import bg.inventory.user.dto.request.CreateUserRequest;
import bg.inventory.user.dto.request.UpdateUserRequest;
import bg.inventory.user.dto.response.RoleResponse;
import bg.inventory.user.dto.response.UserInternalResponse;
import bg.inventory.user.exception.UsuarioNotFoundException;
import bg.inventory.user.model.Role;
import bg.inventory.user.dto.response.UserResponse;
import bg.inventory.user.model.Users;
import bg.inventory.user.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class UserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserResponse createUser(CreateUserRequest request){
        Users user = Users.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .role(Role.BODEGUERO)
                .build();
        Users usersaved = userRepository.save(user);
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
        Users user = userRepository.findById(id).orElseThrow(() -> new UsuarioNotFoundException(id));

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
        Users user = userRepository.findUsersByEmail(email).orElseThrow(() -> new RuntimeException("Email no encontrado."));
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
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new UsuarioNotFoundException(id));
        if (request.getNombre() != null)    user.setNombre(request.getNombre());
        if (request.getApellido() != null)  user.setApellido(request.getApellido());
        if (request.getUsername() != null)  user.setUsername(request.getUsername());
        if (request.getEmail() != null)     user.setEmail(request.getEmail());
        if (request.getRole() != null)      user.setRole(request.getRole());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Users userUpdated = userRepository.save(user);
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
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new UsuarioNotFoundException(id));
        if(request.getRole() != null) user.setRole(request.getRole());

        Users userUpdated = userRepository.save(user);
        return RoleResponse.builder()
                .id(userUpdated.getId())
                .username(userUpdated.getUsername())
                .role(userUpdated.getRole())
                .build();
    }
    public String deleteUser(Long id){
        Users user = userRepository.findById(id).orElseThrow(() -> new UsuarioNotFoundException(id));
        userRepository.deleteById(id);
        return "Usuario eliminado exitosamente";
    }

    public UserInternalResponse getByEmailInternal(String email) {
        Users user = userRepository.findUsersByEmail(email)
                .orElseThrow(() -> new UsuarioNotFoundException(email));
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