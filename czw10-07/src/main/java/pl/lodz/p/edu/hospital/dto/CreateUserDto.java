package pl.lodz.p.edu.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserDto {

    @NotBlank(message = "Login is required")
    @Size(min = 3, max = 50, message = "Login must be between 3 and 50 characters")
    private String login;

    @NotNull(message = "Role is required (ADMIN, MANAGER, PATIENT)")
    private String role;

    // Поля для Patient
    private String firstName;
    private String lastName;

    // Поле для ResourceManager
    private String department;

    // Поле для Admin
    private String adminSealNumber;
}