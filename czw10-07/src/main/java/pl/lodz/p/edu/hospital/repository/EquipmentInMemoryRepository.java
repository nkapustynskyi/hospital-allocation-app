package pl.lodz.p.edu.hospital.repository;

import org.springframework.stereotype.Repository;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("!mongo")
public class EquipmentInMemoryRepository implements EquipmentRepository {

    private final Map<UUID, MedicalEquipment> equipmentMap = new ConcurrentHashMap<>();

    @Override
    public synchronized MedicalEquipment save(MedicalEquipment equipment) {
        if (equipment.getName() == null || equipment.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment name cannot be empty");
        }

        if (equipment.getId() == null) {
            equipment.setId(UUID.randomUUID());
        }

        equipmentMap.put(equipment.getId(), equipment);
        return equipment;
    }

    @Override
    public Optional<MedicalEquipment> findById(UUID id) {
        return Optional.ofNullable(equipmentMap.get(id));
    }

    @Override
    public List<MedicalEquipment> findAll() {
        return new ArrayList<>(equipmentMap.values());
    }

    @Override
    public boolean deleteById(UUID id) {
        return equipmentMap.remove(id) != null;
    }
}