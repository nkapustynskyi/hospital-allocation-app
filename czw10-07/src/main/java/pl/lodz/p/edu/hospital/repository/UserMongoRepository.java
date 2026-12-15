package pl.lodz.p.edu.hospital.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Collation;
import com.mongodb.client.model.CollationStrength;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.ValidationOptions;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import pl.lodz.p.edu.hospital.model.Admin;
import pl.lodz.p.edu.hospital.model.Patient;
import pl.lodz.p.edu.hospital.model.ResourceManager;
import pl.lodz.p.edu.hospital.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.exists;
import static com.mongodb.client.model.Filters.regex;
import static com.mongodb.client.model.Indexes.ascending;

@Repository
@Profile("mongo")
public class UserMongoRepository implements UserRepository {

    private static final String COLLECTION = "users";

    private static final Collation LOGIN_COLLATION = Collation.builder()
            .locale("en")
            .collationStrength(CollationStrength.SECONDARY)
            .build();

    private final MongoCollection<Document> users;

    public UserMongoRepository(MongoDatabase database) {
        Document validator = new Document("$jsonSchema",
                new Document("bsonType", "object")
                        .append("required", List.of("login", "role", "active"))
                        .append("properties", new Document(
                                "_id", new Document("bsonType", "objectId"))
                                .append("login", new Document("bsonType", "string")
                                        .append("minLength", 3)
                                        .append("maxLength", 50)
                                        .append("pattern", "\\S"))
                                .append("role", new Document("enum",
                                        List.of("ADMIN", "MANAGER", "PATIENT")))
                                .append("active", new Document("bsonType", "bool"))));

        if (database.listCollectionNames().into(new ArrayList<>()).contains(COLLECTION)) {
            database.runCommand(new Document("collMod", COLLECTION)
                    .append("validator", validator)
                    .append("validationLevel", "strict")
                    .append("validationAction", "error"));
        } else {
            database.createCollection(COLLECTION, new CreateCollectionOptions()
                    .validationOptions(new ValidationOptions().validator(validator)));
        }

        users = database.getCollection(COLLECTION);
        users.createIndex(ascending("login"), new IndexOptions()
                .name("unique_login")
                .unique(true)
                .collation(LOGIN_COLLATION));
    }

    @Override
    public User save(User user) {
        Document fields = toDocument(user);

        try {
            if (user.getId() == null) {
                Document saved = users.findOneAndUpdate(
                        exists("_id", false),
                        new Document("$setOnInsert", fields),
                        new FindOneAndUpdateOptions()
                                .upsert(true)
                                .returnDocument(ReturnDocument.AFTER));

                if (saved == null) {
                    throw new IllegalStateException("MongoDB did not return the created user");
                }

                user.setId(MongoIds.toUuid(saved.getObjectId("_id")));
                return user;
            }

            ObjectId id = MongoIds.toObjectId(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Invalid user ID: " + user.getId()));

            if (users.replaceOne(eq("_id", id), fields).getMatchedCount() == 0) {
                throw new IllegalArgumentException("User not found with ID: " + user.getId());
            }

            return user;
        } catch (MongoException ex) {
            if (ex.getCode() == 11000) {
                throw new IllegalArgumentException(
                        "User with login " + user.getLogin() + " already exists", ex);
            }
            if (ex.getCode() == 121) {
                throw new IllegalArgumentException("Invalid user data", ex);
            }
            throw ex;
        }
    }

    @Override
    public Optional<User> findById(UUID id) {
        return MongoIds.toObjectId(id)
                .map(objectId -> users.find(eq("_id", objectId)).first())
                .map(this::toUser);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        if (login == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(users.find(eq("login", login))
                        .collation(LOGIN_COLLATION)
                        .first())
                .map(this::toUser);
    }

    @Override
    public List<User> findByLoginMatching(String fragment) {
        if (fragment == null || fragment.isEmpty()) {
            return List.of();
        }

        return users.find(regex("login", Pattern.quote(fragment), "i"))
                .map(this::toUser)
                .into(new ArrayList<>());
    }

    @Override
    public List<User> findAll() {
        return users.find().map(this::toUser).into(new ArrayList<>());
    }

    private Document toDocument(User user) {
        Document fields = new Document("login", user.getLogin())
                .append("active", user.isActive());

        if (user instanceof Patient patient) {
            return fields.append("role", "PATIENT")
                    .append("firstName", patient.getFirstName())
                    .append("lastName", patient.getLastName());
        }
        if (user instanceof Admin admin) {
            return fields.append("role", "ADMIN")
                    .append("adminSealNumber", admin.getAdminSealNumber());
        }
        if (user instanceof ResourceManager manager) {
            return fields.append("role", "MANAGER")
                    .append("department", manager.getDepartment());
        }

        throw new IllegalArgumentException("Unsupported user type");
    }

    private User toUser(Document document) {
        UUID id = MongoIds.toUuid(document.getObjectId("_id"));
        String login = document.getString("login");
        boolean active = document.getBoolean("active");

        return switch (document.getString("role")) {
            case "PATIENT" -> Patient.builder()
                    .id(id)
                    .login(login)
                    .active(active)
                    .firstName(document.getString("firstName"))
                    .lastName(document.getString("lastName"))
                    .build();
            case "ADMIN" -> Admin.builder()
                    .id(id)
                    .login(login)
                    .active(active)
                    .adminSealNumber(document.getString("adminSealNumber"))
                    .build();
            case "MANAGER" -> ResourceManager.builder()
                    .id(id)
                    .login(login)
                    .active(active)
                    .department(document.getString("department"))
                    .build();
            default -> throw new IllegalStateException("Unknown role in MongoDB");
        };
    }
}