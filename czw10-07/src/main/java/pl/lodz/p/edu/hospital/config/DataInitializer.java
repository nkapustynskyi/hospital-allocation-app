package pl.lodz.p.edu.hospital.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.lodz.p.edu.hospital.model.Admin;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;
import pl.lodz.p.edu.hospital.model.Patient;
import pl.lodz.p.edu.hospital.model.ResourceManager;
import pl.lodz.p.edu.hospital.service.EquipmentService;
import pl.lodz.p.edu.hospital.service.UserService;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final EquipmentService equipmentService;

    public DataInitializer(UserService userService, EquipmentService equipmentService) {
        this.userService = userService;
        this.equipmentService = equipmentService;
    }

    @Override
    public void run(String... args) {

        Admin admin = Admin.builder()
                .login("admin")
                .active(true)
                .adminSealNumber("SEAL-001")
                .build();

        ResourceManager manager = ResourceManager.builder()
                .login("manager_doc")
                .active(true)
                .department("Cardiology")
                .build();

        Patient patient1 = Patient.builder()
                .login("patient_jan")
                .active(true)
                .firstName("Jan")
                .lastName("Kowalski")
                .build();

        Patient patient2 = Patient.builder()
                .login("patient_anna")
                .active(false) // Неактивний пацієнт для тестування негативних сценаріїв
                .firstName("Anna")
                .lastName("Nowak")
                .build();

        if (userService.getAllUsers().isEmpty()) {
                userService.saveUser(admin);
                userService.saveUser(manager);
                userService.saveUser(patient1);
                userService.saveUser(patient2);
        }


        MedicalEquipment mriScanner = MedicalEquipment.builder()
                .name("MRI Scanner 3T")
                .serialNumber("SN-MRI-2024-01")
                .build();

        MedicalEquipment ultrasound = MedicalEquipment.builder()
                .name("Ultrasound HD11")
                .serialNumber("SN-USG-2024-02")
                .build();

        if (equipmentService.getAllEquipment().isEmpty()) {
                equipmentService.saveEquipment(mriScanner);
                equipmentService.saveEquipment(ultrasound);
        }

        System.out.println(">>> Initial data loaded successfully!");
    }
}