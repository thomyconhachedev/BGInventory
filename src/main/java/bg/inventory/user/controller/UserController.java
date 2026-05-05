package bg.inventory.user.controller;

import bg.inventory.user.dto.request.ChangeRoleRequest;
import bg.inventory.user.dto.request.CreateUserRequest;
import bg.inventory.user.dto.request.UpdateUserRequest;
import bg.inventory.user.dto.response.RoleResponse;
import bg.inventory.user.dto.response.UserResponse;
import bg.inventory.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/users")
@RestController
@RequiredArgsConstructor
public class UserController{

    private final UserService userService;

    // GET MAPPING's
    @GetMapping()
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/findById/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }
    @GetMapping("/findByEmail/{email}")
    public ResponseEntity<UserResponse> getByEmail(@PathVariable String email){
        return ResponseEntity.ok(userService.getByEmail(email));
    }

    //POST MAPPING 's
    @PostMapping()
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid CreateUserRequest request){
        return ResponseEntity.ok(userService.createUser(request));
    }


    //PATCH MAPPING's
    @PatchMapping("/update/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody @Valid UpdateUserRequest request){
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @PatchMapping("/changeRole/{id}")
    public ResponseEntity<RoleResponse> changeRole(@PathVariable Long id, @RequestBody @Valid ChangeRoleRequest request){
        return ResponseEntity.ok(userService.changeRole(id, request));
    }

    //DELETE MAPPING's
    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id){
        return ResponseEntity.ok(userService.deleteUser(id));
    }
}
