package pl.lodz.p.edu.hospital.repository;

import org.springframework.stereotype.Repository;
import pl.lodz.p.edu.hospital.model.MedicalReservation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import org.springframework.context.annotation.Profile;

@Repository
@Profile("!mongo")
public class ReservationInMemoryRepository implements ReservationRepository {

    private final Map<UUID, MedicalReservation> allocationMap = new ConcurrentHashMap<>();

    @Override
    public synchronized MedicalReservation save(MedicalReservation reservation) {
        if (reservation.getPatient() == null || reservation.getEquipment() == null) {
            throw new IllegalArgumentException("Patient and Equipment are required for allocation");
        }
        if (reservation.getStartTime() == null) {
            throw new IllegalArgumentException("Start time cannot be null");
        }

        if (reservation.getId() == null) {
            reservation.setId(UUID.randomUUID());
        }

        allocationMap.put(reservation.getId(), reservation);
        return reservation;
    }

    @Override
    public Optional<MedicalReservation> findById(UUID id) {
        return Optional.ofNullable(allocationMap.get(id));
    }

    @Override
    public List<MedicalReservation> findAll() {
        return new ArrayList<>(allocationMap.values());
    }

    @Override
    public List<MedicalReservation> findByPatientId(UUID patientId) {
        if (patientId == null) return new ArrayList<>();
        return allocationMap.values().stream()
                .filter(a -> a.getPatient() != null && patientId.equals(a.getPatient().getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalReservation> findByEquipmentId(UUID equipmentId) {
        if (equipmentId == null) return new ArrayList<>();
        return allocationMap.values().stream()
                .filter(a -> a.getEquipment() != null && equipmentId.equals(a.getEquipment().getId()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(UUID id) {
        return allocationMap.remove(id) != null;
    }

    @Override
    public List<MedicalReservation> findByPatientIdAndCompletion(
            UUID patientId, boolean completed, LocalDateTime now) {

        return allocationMap.values().stream()
                .filter(reservation -> patientId.equals(reservation.getPatient().getId()))
                .filter(reservation -> isCompleted(reservation, now) == completed)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalReservation> findByEquipmentIdAndCompletion(
            UUID equipmentId, boolean completed, LocalDateTime now) {

        return allocationMap.values().stream()
                .filter(reservation -> equipmentId.equals(reservation.getEquipment().getId()))
                .filter(reservation -> isCompleted(reservation, now) == completed)
                .collect(Collectors.toList());
    }

    private boolean isCompleted(MedicalReservation reservation, LocalDateTime now) {
        LocalDateTime endTime = reservation.getEndTime();
        return endTime != null && !endTime.isAfter(now);
    }



}