package pl.lodz.p.edu.hospital.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.ValidationOptions;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.exists;

@Repository
@Profile("mongo")
public class EquipmentMongoRepository implements EquipmentRepository {

    private static final String COLLECTION = "equipment";

    private final MongoCollection<Document> equipment;

    public EquipmentMongoRepository(MongoDatabase database) {
        Document properties = new Document("_id", new Document("bsonType", "objectId"))
                .append("name", new Document("bsonType", "string")
                        .append("minLength", 2)
                        .append("maxLength", 100)
                        .append("pattern", "\\S"))
                .append("serialNumber", new Document("bsonType", "string")
                        .append("pattern", "\\S"));

        Document validator = new Document("$jsonSchema",
                new Document("bsonType", "object")
                        .append("required", List.of("name", "serialNumber"))
                        .append("properties", properties));

        if (database.listCollectionNames().into(new ArrayList<>()).contains(COLLECTION)) {
            database.runCommand(new Document("collMod", COLLECTION)
                    .append("validator", validator)
                    .append("validationLevel", "strict")
                    .append("validationAction", "error"));
        } else {
            database.createCollection(COLLECTION, new CreateCollectionOptions()
                    .validationOptions(new ValidationOptions().validator(validator)));
        }

        equipment = database.getCollection(COLLECTION);
    }

    @Override
    public MedicalEquipment save(MedicalEquipment item) {
        Document fields = new Document("name", item.getName())
                .append("serialNumber", item.getSerialNumber());

        try {
            if (item.getId() == null) {
                Document saved = equipment.findOneAndUpdate(
                        exists("_id", false),
                        new Document("$setOnInsert", fields),
                        new FindOneAndUpdateOptions()
                                .upsert(true)
                                .returnDocument(ReturnDocument.AFTER));

                if (saved == null) {
                    throw new IllegalStateException(
                            "MongoDB did not return the created equipment");
                }

                item.setId(MongoIds.toUuid(saved.getObjectId("_id")));
                return item;
            }

            ObjectId id = MongoIds.toObjectId(item.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Invalid equipment ID: " + item.getId()));

            if (equipment.replaceOne(eq("_id", id), fields).getMatchedCount() == 0) {
                throw new IllegalArgumentException(
                        "Equipment not found with ID: " + item.getId());
            }

            return item;
        } catch (MongoException ex) {
            if (ex.getCode() == 121) {
                throw new IllegalArgumentException("Invalid equipment data", ex);
            }
            throw ex;
        }
    }

    @Override
    public Optional<MedicalEquipment> findById(UUID id) {
        return MongoIds.toObjectId(id)
                .map(objectId -> equipment.find(eq("_id", objectId)).first())
                .map(this::toEquipment);
    }

    @Override
    public List<MedicalEquipment> findAll() {
        return equipment.find().map(this::toEquipment).into(new ArrayList<>());
    }

    @Override
    public boolean deleteById(UUID id) {
        return MongoIds.toObjectId(id)
                .map(objectId -> equipment.deleteOne(eq("_id", objectId)).getDeletedCount() == 1)
                .orElse(false);
    }

    private MedicalEquipment toEquipment(Document document) {
        return MedicalEquipment.builder()
                .id(MongoIds.toUuid(document.getObjectId("_id")))
                .name(document.getString("name"))
                .serialNumber(document.getString("serialNumber"))
                .build();
    }
}