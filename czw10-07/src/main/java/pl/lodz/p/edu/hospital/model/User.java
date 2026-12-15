package pl.lodz.p.edu.hospital.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Objects;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class User {
    private UUID id;
    private String login;
    private boolean active;

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof User user)) {
            return false;
        }

        return id != null && id.equals(user.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hashCode(id);
    }
}