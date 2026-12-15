package pl.lodz.p.edu.hospital.repository;

import pl.lodz.p.edu.hospital.model.MedicalEquipment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EquipmentRepository {
    MedicalEquipment save(MedicalEquipment equipment);
    Optional<MedicalEquipment> findById(UUID id);
    List<MedicalEquipment> findAll();
    boolean deleteById(UUID id);
}