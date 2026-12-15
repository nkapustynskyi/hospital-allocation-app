package pl.lodz.p.edu.hospital.service;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;
import pl.lodz.p.edu.hospital.model.MedicalReservation;
import pl.lodz.p.edu.hospital.model.Patient;
import pl.lodz.p.edu.hospital.model.User;
import pl.lodz.p.edu.hospital.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserService userService;
    private final EquipmentService equipmentService;
    private final WriteLock writeLock;

    public ReservationService(
            ReservationRepository reservationRepository,
            UserService userService,
            EquipmentService equipmentService,
            WriteLock writeLock) {

        this.reservationRepository = reservationRepository;
        this.userService = userService;
        this.equipmentService = equipmentService;
        this.writeLock = writeLock;
    }

    public MedicalReservation createReservation(
            UUID patientId, UUID equipmentId, LocalDateTime startTime) {

        return writeLock.call(() -> {
            User user = userService.getUserById(patientId);

            if (!(user instanceof Patient patient)) {
                throw new IllegalArgumentException(
                        "User must be a Patient to allocate resources"
                );
            }

            if (!patient.isActive()) {
                throw new IllegalStateException(
                        "Inactive patient cannot create allocations!"
                );
            }

            MedicalEquipment equipment = equipmentService.getEquipmentById(equipmentId);
            LocalDateTime now = LocalDateTime.now();

            boolean occupied = !reservationRepository
                    .findByEquipmentIdAndCompletion(equipmentId, false, now)
                    .isEmpty();

            if (occupied) {
                throw new IllegalStateException(
                        "Resource is currently allocated and not available!"
                );
            }

            MedicalReservation reservation = MedicalReservation.builder()
                    .patient(patient)
                    .equipment(equipment)
                    .startTime(startTime != null ? startTime : now)
                    .endTime(null)
                    .build();

            return reservationRepository.save(reservation);
        });
    }

    public List<MedicalReservation> getAllReservations(){
        return reservationRepository.findAll();
    }

    public MedicalReservation getReservationById(UUID id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation not found with ID: " + id
                ));
    }

    public List<MedicalReservation> getPastReservationsForPatient(UUID patientId) {
        return reservationRepository.findByPatientIdAndCompletion(
                patientId, true, LocalDateTime.now()
        );
    }

    public List<MedicalReservation> getCurrentReservationsForPatient(UUID patientId) {
        return reservationRepository.findByPatientIdAndCompletion(
                patientId, false, LocalDateTime.now()
        );
    }

    public List<MedicalReservation> getPastReservationsForEquipment(UUID equipmentId) {
        return reservationRepository.findByEquipmentIdAndCompletion(
                equipmentId, true, LocalDateTime.now()
        );
    }

    public List<MedicalReservation> getCurrentReservationsForEquipment(UUID equipmentId) {
        return reservationRepository.findByEquipmentIdAndCompletion(
                equipmentId, false, LocalDateTime.now()
        );
    }

    public MedicalReservation endReservation(UUID reservationId) {
        return writeLock.call(() -> {
            MedicalReservation reservation = getReservationById(reservationId);

            if (reservation.getEndTime() != null) {
                return reservation;
            }

            LocalDateTime now = LocalDateTime.now();

            if (now.isBefore(reservation.getStartTime())) {
                throw new IllegalStateException(
                        "Cannot end a reservation before its start time"
                );
            }

            reservation.setEndTime(now);
            return reservationRepository.save(reservation);
        });
    }

    public void deleteReservation(UUID reservationId) {
        writeLock.run(() -> {
            MedicalReservation reservation = getReservationById(reservationId);

            if (reservation.getEndTime() != null) {
                throw new IllegalStateException(
                        "Cannot delete ended reservation! Only active/unfinished allocations can be deleted."
                );
            }

            reservationRepository.deleteById(reservationId);
        });
    }
}