package pl.lodz.p.edu.hospital.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.edu.hospital.model.Admin;
import pl.lodz.p.edu.hospital.model.Patient;
import pl.lodz.p.edu.hospital.model.ResourceManager;
import pl.lodz.p.edu.hospital.model.User;
import pl.lodz.p.edu.hospital.service.UserService;
import pl.lodz.p.edu.hospital.dto.CreateUserDto;
import org.springframework.web.context.annotation.RequestScope;

import java.util.List;
import java.util.UUID;

@RestController
@RequestScope
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // CRU - Create (Створення користувача відповідного типу)
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserDto dto) {
        User user;
        String role = dto.getRole().toUpperCase();

        switch (role) {
            case "ADMIN":
                user = Admin.builder()
                        .login(dto.getLogin())
                        .active(true)
                        .adminSealNumber(dto.getAdminSealNumber())
                        .build();
                break;
            case "MANAGER":
                user = ResourceManager.builder()
                        .login(dto.getLogin())
                        .active(true)
                        .department(dto.getDepartment())
                        .build();
                break;
            case "PATIENT":
                user = Patient.builder()
                        .login(dto.getLogin())
                        .active(true)
                        .firstName(dto.getFirstName())
                        .lastName(dto.getLastName())
                        .build();
                break;
            default:
                throw new IllegalArgumentException("Invalid role. Allowed values: ADMIN, MANAGER, PATIENT");
        }

        User created = userService.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // CRU - Read (Отримання всіх користувачів)
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Wyszukiwanie po kluczu (ID)
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Wyszukiwanie po loginie (Exact match)
    @GetMapping("/search/exact")
    public ResponseEntity<User> getUserByLoginExact(@RequestParam String login) {
        return ResponseEntity.ok(userService.getUserByLoginExact(login));
    }

    // Wyszukiwanie po loginie (Matching / fragment)
    @GetMapping("/search/matching")
    public ResponseEntity<List<User>> getUsersByLoginMatching(@RequestParam String login) {
        return ResponseEntity.ok(userService.getUsersByLoginMatching(login));
    }

    // Aktywacja użytkownika
    @PostMapping("/{id}/activate")
    public ResponseEntity<User> activateUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.activateUser(id));
    }

    // Dezaktywacja użytkownika
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<User> deactivateUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.deactivateUser(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody CreateUserDto dto) {

        return ResponseEntity.ok(userService.updateUser(id, dto));
    }
}