package pl.lodz.p.edu.hospital.repository;

import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import pl.lodz.p.edu.hospital.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


@Repository
@Profile("!mongo")
public class UserInMemoryRepository implements UserRepository {

    // ConcurrentHashMap забезпечує безпечний доступ у багатопотоковому середовищі
    private final Map<UUID, User> users = new ConcurrentHashMap<>();

    @Override
    public synchronized User save(User user) {
        if (user.getLogin() == null || user.getLogin().trim().isEmpty()) {
            throw new IllegalArgumentException("Login cannot be empty");
        }

        // Перевірка унікальності логіну
        boolean loginExists = users.values().stream()
                .anyMatch(u -> u.getLogin().equalsIgnoreCase(user.getLogin()) && !u.getId().equals(user.getId()));

        if (loginExists) {
            throw new IllegalArgumentException("User with login " + user.getLogin() + " already exists");
        }

        if (user.getId() == null) {
            user.setId(UUID.randomUUID());
        }

        users.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByLogin(String login) {
        if (login == null) return Optional.empty();
        return users.values().stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login))
                .findFirst();
    }

    @Override
    public List<User> findByLoginMatching(String loginFragment) {
        if (loginFragment == null || loginFragment.isEmpty()) {
            return new ArrayList<>();
        }
        return users.values().stream()
                .filter(u -> u.getLogin().toLowerCase().contains(loginFragment.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }
}