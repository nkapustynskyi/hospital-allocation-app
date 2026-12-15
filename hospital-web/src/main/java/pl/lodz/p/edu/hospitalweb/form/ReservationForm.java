package pl.lodz.p.edu.hospitalweb.form;

import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.UUID;


public class ReservationForm {
    @NotNull
    private UUID patientId;

    @NotNull
    private UUID equipmentId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime startTime;


    public UUID getPatientId(){
        return patientId;
    }

    public void setPatientId(UUID patientId){
        this.patientId = patientId;
    }

    public UUID getEquipmentId(){
        return equipmentId;
    }

    public void setEquipmentId(UUID equipmentId){
        this.equipmentId = equipmentId;
    }

    public LocalDateTime getStartTime(){
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime){
        this.startTime = startTime;
    }
}
