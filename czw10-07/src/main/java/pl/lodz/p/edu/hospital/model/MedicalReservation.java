package pl.lodz.p.edu.hospital.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalReservation {
    private UUID id;
    private Patient patient;
    private MedicalEquipment equipment;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MedicalReservation allocation = (MedicalReservation) o;
        return Objects.equals(id, allocation.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}