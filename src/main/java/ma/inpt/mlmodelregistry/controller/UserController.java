
package ma.inpt.mlmodelregistry.controller;

import ma.inpt.mlmodelregistry.dto.*;
import ma.inpt.mlmodelregistry.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ListResponse<UserPreviewDTO>> getAllUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                userService.getAllUsers(page, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserFullDTO> getUserById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                userService.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<UserFullDTO> createUser(
            @Valid @RequestBody UserCreateDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(dto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserFullDTO> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateDTO dto) {

        return ResponseEntity.ok(
                userService.updateUser(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
