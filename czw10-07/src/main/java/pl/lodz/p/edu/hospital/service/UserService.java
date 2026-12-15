package pl.lodz.p.edu.hospital.service;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import pl.lodz.p.edu.hospital.dto.CreateUserDto;
import pl.lodz.p.edu.hospital.model.Admin;
import pl.lodz.p.edu.hospital.model.Patient;
import pl.lodz.p.edu.hospital.model.ResourceManager;
import pl.lodz.p.edu.hospital.model.User;
import pl.lodz.p.edu.hospital.repository.UserRepository;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class UserService {

    private final UserRepository userRepository;
    private final WriteLock writeLock;

    public UserService(UserRepository userRepository, WriteLock writeLock) {
        this.userRepository = userRepository;
        this.writeLock = writeLock;
    }

    public User saveUser(User user) {
        return writeLock.call(() -> userRepository.save(user));
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with ID: " + id
                ));
    }

    public User getUserByLoginExact(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with login: " + login
                ));
    }

    public List<User> getUsersByLoginMatching(String loginFragment) {
        return userRepository.findByLoginMatching(loginFragment);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User activateUser(UUID id) {
        return writeLock.call(() -> {
            User user = getUserById(id);
            user.setActive(true);
            return userRepository.save(user);
        });
    }

    public User deactivateUser(UUID id) {
        return writeLock.call(() -> {
            User user = getUserById(id);
            user.setActive(false);
            return userRepository.save(user);
        });
    }

    public User updateUser(UUID id, CreateUserDto dto) {
        return writeLock.call(() -> {
            User existing = getUserById(id);
            String role = dto.getRole().toUpperCase(Locale.ROOT);

            User updated;

            if (existing instanceof Patient && role.equals("PATIENT")) {
                updated = Patient.builder()
                        .id(existing.getId())
                        .login(dto.getLogin())
                        .active(existing.isActive())
                        .firstName(dto.getFirstName())
                        .lastName(dto.getLastName())
                        .build();
            } else if (existing instanceof Admin && role.equals("ADMIN")) {
                updated = Admin.builder()
                        .id(existing.getId())
                        .login(dto.getLogin())
                        .active(existing.isActive())
                        .adminSealNumber(dto.getAdminSealNumber())
                        .build();
            } else if (existing instanceof ResourceManager && role.equals("MANAGER")) {
                updated = ResourceManager.builder()
                        .id(existing.getId())
                        .login(dto.getLogin())
                        .active(existing.isActive())
                        .department(dto.getDepartment())
                        .build();
            } else {
                throw new IllegalArgumentException(
                        "Role must match the existing user type"
                );
            }

            return userRepository.save(updated);
        });
    }
}