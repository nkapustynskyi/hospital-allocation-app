package pl.lodz.p.edu.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReservationDto {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Equipment ID is required")
    private UUID equipmentId;

    private LocalDateTime startTime; // Може бути null (тоді запишеться LocalDateTime.now())
}