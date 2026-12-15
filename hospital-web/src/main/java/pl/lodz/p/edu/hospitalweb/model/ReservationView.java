package pl.lodz.p.edu.hospitalweb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReservationView(UUID id, PatientView patient, EquipmentView equipment, LocalDateTime startTime, LocalDateTime endTime) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PatientView(String login){}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EquipmentView (String name){}

}
