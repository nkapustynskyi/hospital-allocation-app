package pl.lodz.p.edu.hospital.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.edu.hospital.dto.CreateReservationDto;
import pl.lodz.p.edu.hospital.model.MedicalReservation;
import pl.lodz.p.edu.hospital.service.ReservationService;
import org.springframework.web.context.annotation.RequestScope;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestScope
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // Utworzenie alokacji
    @PostMapping
    public ResponseEntity<MedicalReservation> createReservation(@Valid @RequestBody CreateReservationDto dto) {
        MedicalReservation created = reservationService.createReservation(
                dto.getPatientId(),
                dto.getEquipmentId(),
                dto.getStartTime()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping 
    public ResponseEntity<List<MedicalReservation>> getAllReservation(@RequestParam(defaultValue = "") String login){
        String query = login.strip().toLowerCase(Locale.ROOT);
        List<MedicalReservation> reservations = reservationService.getAllReservations();
        if (!query.isEmpty()) {
            reservations = reservations.stream()
                    .filter(reservation -> reservation.getPatient().getLogin().toLowerCase(Locale.ROOT).contains(query))
                    .toList();
        }
        return ResponseEntity.ok(reservations);
    }

    // Wyszukiwanie po ID
    @GetMapping("/{id}")
    public ResponseEntity<MedicalReservation> getReservationById(@PathVariable UUID id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    // Pobranie minionych alokacji dla Klienta
    @GetMapping("/patient/{patientId}/past")
    public ResponseEntity<List<MedicalReservation>> getPastReservationsForPatient(@PathVariable UUID patientId) {
        return ResponseEntity.ok(reservationService.getPastReservationsForPatient(patientId));
    }

    // Pobranie bieżących alokacji dla Klienta
    @GetMapping("/patient/{patientId}/current")
    public ResponseEntity<List<MedicalReservation>> getCurrentReservationsForPatient(@PathVariable UUID patientId) {
        return ResponseEntity.ok(reservationService.getCurrentReservationsForPatient(patientId));
    }

    // Pobranie minionych alokacji dla Zasobu
    @GetMapping("/equipment/{equipmentId}/past")
    public ResponseEntity<List<MedicalReservation>> getPastReservationsForEquipment(@PathVariable UUID equipmentId) {
        return ResponseEntity.ok(reservationService.getPastReservationsForEquipment(equipmentId));
    }

    // Pobranie bieżących alokacji dla Zasobu
    @GetMapping("/equipment/{equipmentId}/current")
    public ResponseEntity<List<MedicalReservation>> getCurrentReservationsForEquipment(@PathVariable UUID equipmentId) {
        return ResponseEntity.ok(reservationService.getCurrentReservationsForEquipment(equipmentId));
    }

    // Zakończenie alokacji
    @PostMapping("/{id}/end")
    public ResponseEntity<MedicalReservation> endReservation(@PathVariable UUID id) {
        return ResponseEntity.ok(reservationService.endReservation(id));
    }

    // Usuwanie alokacji (tylko niezakończone)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable UUID id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }
}