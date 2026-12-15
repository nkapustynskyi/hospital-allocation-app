package pl.lodz.p.edu.hospital.repository;

import pl.lodz.p.edu.hospital.model.MedicalReservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDateTime;

public interface ReservationRepository {
    MedicalReservation save(MedicalReservation medicalReservation);
    Optional<MedicalReservation> findById(UUID id);
    List<MedicalReservation> findAll();
    List<MedicalReservation> findByPatientId(UUID patientId);
    List<MedicalReservation> findByEquipmentId(UUID equipmentId);
    boolean deleteById(UUID id);


    List<MedicalReservation> findByPatientIdAndCompletion(
        UUID patientId, boolean completed, LocalDateTime now);

    List<MedicalReservation> findByEquipmentIdAndCompletion(
        UUID equipmentId, boolean completed, LocalDateTime now);
}