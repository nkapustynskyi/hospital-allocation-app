package pl.lodz.p.edu.hospital.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.edu.hospital.dto.CreateEquipmentDto;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;
import pl.lodz.p.edu.hospital.service.EquipmentService;
import org.springframework.web.context.annotation.RequestScope;

import java.util.List;
import java.util.UUID;

@RestController
@RequestScope
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    // CRUD - Create
    @PostMapping
    public ResponseEntity<MedicalEquipment> createEquipment(@Valid @RequestBody CreateEquipmentDto dto) {
        MedicalEquipment equipment = MedicalEquipment.builder()
                .name(dto.getName())
                .serialNumber(dto.getSerialNumber())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.saveEquipment(equipment));
    }

    // CRUD - Read List
    @GetMapping
    public ResponseEntity<List<MedicalEquipment>> getAllEquipment() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    // CRUD - Read by Key (ID)
    @GetMapping("/{id}")
    public ResponseEntity<MedicalEquipment> getEquipmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(equipmentService.getEquipmentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalEquipment> updateEquipment(
            @PathVariable UUID id,
            @Valid @RequestBody CreateEquipmentDto dto) {

        return ResponseEntity.ok(
                equipmentService.updateEquipment(id, dto.getName(), dto.getSerialNumber())
        );
    }

    // CRUD - Delete (тільки якщо немає прив'язаних алокацій)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable UUID id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }
}