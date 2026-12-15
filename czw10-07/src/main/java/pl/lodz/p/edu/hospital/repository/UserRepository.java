package pl.lodz.p.edu.hospital.repository;

import pl.lodz.p.edu.hospital.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByLogin(String login);
    List<User> findByLoginMatching(String loginFragment);
    List<User> findAll();
}