package pl.lodz.p.edu.hospital.service;

import org.springframework.stereotype.Service;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;
import pl.lodz.p.edu.hospital.repository.EquipmentRepository;
import pl.lodz.p.edu.hospital.repository.ReservationRepository;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;


import java.util.List;
import java.util.UUID;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final ReservationRepository reservationRepository;
    private final WriteLock writeLock;

    public EquipmentService(EquipmentRepository equipmentRepository, ReservationRepository reservationRepository, WriteLock writeLock) {
        this.equipmentRepository = equipmentRepository;
        this.reservationRepository = reservationRepository;
        this.writeLock = writeLock;
    }



    // Read by Key (ID)
    public MedicalEquipment getEquipmentById(UUID id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found with ID: " + id));
    }

    // Read List
    public List<MedicalEquipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    public MedicalEquipment saveEquipment(MedicalEquipment equipment) {
        return writeLock.call(() -> equipmentRepository.save(equipment));
    }

    public MedicalEquipment updateEquipment(UUID id, String name, String serialNumber) {
        return writeLock.call(() -> {
            MedicalEquipment existing = getEquipmentById(id);
            existing.setName(name);
            existing.setSerialNumber(serialNumber);
            return equipmentRepository.save(existing);
        });
    }

    public void deleteEquipment(UUID id) {
        writeLock.run(() -> {
            getEquipmentById(id);

            if (!reservationRepository.findByEquipmentId(id).isEmpty()) {
                throw new IllegalStateException(
                        "Cannot delete equipment that has existing allocations!"
                );
            }

            equipmentRepository.deleteById(id);
        });
    }


    
}