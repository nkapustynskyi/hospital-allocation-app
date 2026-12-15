package pl.lodz.p.edu.hospital.repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.ValidationOptions;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import pl.lodz.p.edu.hospital.model.MedicalEquipment;
import pl.lodz.p.edu.hospital.model.MedicalReservation;
import pl.lodz.p.edu.hospital.model.Patient;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.exists;
import static com.mongodb.client.model.Filters.gt;
import static com.mongodb.client.model.Filters.lte;
import static com.mongodb.client.model.Filters.or;
import static com.mongodb.client.model.Indexes.ascending;

@Repository
@Profile("mongo")
public class ReservationMongoRepository implements ReservationRepository {

    private static final String COLLECTION = "reservations";

    private final MongoCollection<Document> reservations;
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;

    public ReservationMongoRepository(
            MongoDatabase database,
            UserRepository userRepository,
            EquipmentRepository equipmentRepository) {

        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;

        Document properties = new Document("_id", new Document("bsonType", "objectId"))
                .append("patientId", new Document("bsonType", "objectId"))
                .append("equipmentId", new Document("bsonType", "objectId"))
                .append("startTime", new Document("bsonType", "date"))
                .append("endTime", new Document("bsonType", List.of("date", "null")));

        Document validator = new Document("$jsonSchema",
                new Document("bsonType", "object")
                        .append("required", List.of(
                                "patientId", "equipmentId", "startTime", "endTime"))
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

        reservations = database.getCollection(COLLECTION);
        reservations.createIndex(ascending("patientId", "endTime"));
        reservations.createIndex(ascending("equipmentId", "endTime"));
        reservations.createIndex(ascending("equipmentId"), new IndexOptions()
                .name("unique_open_reservation_per_equipment")
                .unique(true)
                .partialFilterExpression(eq("endTime", null)));
    }

    @Override
    public MedicalReservation save(MedicalReservation reservation) {
        Document fields = new Document(
                "patientId", requireObjectId(reservation.getPatient().getId()))
                .append("equipmentId", requireObjectId(reservation.getEquipment().getId()))
                .append("startTime", toDate(reservation.getStartTime()))
                .append("endTime", toDate(reservation.getEndTime()));

        try {
            if (reservation.getId() == null) {
                Document saved = reservations.findOneAndUpdate(
                        exists("_id", false),
                        new Document("$setOnInsert", fields),
                        new FindOneAndUpdateOptions()
                                .upsert(true)
                                .returnDocument(ReturnDocument.AFTER));

                if (saved == null) {
                    throw new IllegalStateException(
                            "MongoDB did not return the created reservation");
                }

                return toReservation(saved);
            }

            ObjectId id = requireObjectId(reservation.getId());

            if (reservations.replaceOne(eq("_id", id), fields).getMatchedCount() == 0) {
                throw new IllegalArgumentException(
                        "Reservation not found with ID: " + reservation.getId());
            }

            return toReservation(fields.append("_id", id));
        } catch (MongoException ex) {
            if (ex.getCode() == 11000) {
                throw new IllegalStateException(
                        "Resource already has an open reservation", ex);
            }
            if (ex.getCode() == 121) {
                throw new IllegalArgumentException("Invalid reservation data", ex);
            }
            throw ex;
        }
    }

    @Override
    public Optional<MedicalReservation> findById(UUID id) {
        return MongoIds.toObjectId(id)
                .map(objectId -> reservations.find(eq("_id", objectId)).first())
                .map(this::toReservation);
    }

    @Override
    public List<MedicalReservation> findAll() {
        return reservations.find().map(this::toReservation).into(new ArrayList<>());
    }

    @Override
    public List<MedicalReservation> findByPatientId(UUID patientId) {
        return findByReference("patientId", patientId);
    }

    @Override
    public List<MedicalReservation> findByEquipmentId(UUID equipmentId) {
        return findByReference("equipmentId", equipmentId);
    }

    @Override
    public List<MedicalReservation> findByPatientIdAndCompletion(
            UUID patientId, boolean completed, LocalDateTime now) {

        return findByReferenceAndCompletion("patientId", patientId, completed, now);
    }

    @Override
    public List<MedicalReservation> findByEquipmentIdAndCompletion(
            UUID equipmentId, boolean completed, LocalDateTime now) {

        return findByReferenceAndCompletion("equipmentId", equipmentId, completed, now);
    }

    @Override
    public boolean deleteById(UUID id) {
        return MongoIds.toObjectId(id)
                .map(objectId ->
                        reservations.deleteOne(eq("_id", objectId)).getDeletedCount() == 1)
                .orElse(false);
    }

    private List<MedicalReservation> findByReference(String field, UUID id) {
        return MongoIds.toObjectId(id)
                .map(objectId -> find(eq(field, objectId)))
                .orElseGet(List::of);
    }

    private List<MedicalReservation> findByReferenceAndCompletion(
            String field, UUID id, boolean completed, LocalDateTime now) {

        Date cutoff = toDate(now);
        Bson status = completed
                ? lte("endTime", cutoff)
                : or(eq("endTime", null), gt("endTime", cutoff));

        return MongoIds.toObjectId(id)
                .map(objectId -> find(and(eq(field, objectId), status)))
                .orElseGet(List::of);
    }

    private List<MedicalReservation> find(Bson filter) {
        return reservations.find(filter)
                .map(this::toReservation)
                .into(new ArrayList<>());
    }

    private MedicalReservation toReservation(Document document) {
        UUID patientId = MongoIds.toUuid(document.getObjectId("patientId"));
        UUID equipmentId = MongoIds.toUuid(document.getObjectId("equipmentId"));

        Patient patient = userRepository.findById(patientId)
                .filter(Patient.class::isInstance)
                .map(Patient.class::cast)
                .orElseThrow(() -> new IllegalStateException(
                        "Reservation references a missing or invalid patient: " + patientId));

        MedicalEquipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Reservation references missing equipment: " + equipmentId));

        return MedicalReservation.builder()
                .id(MongoIds.toUuid(document.getObjectId("_id")))
                .patient(patient)
                .equipment(equipment)
                .startTime(toLocalDateTime(document.getDate("startTime")))
                .endTime(toLocalDateTime(document.getDate("endTime")))
                .build();
    }

    private static ObjectId requireObjectId(UUID id) {
        return MongoIds.toObjectId(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid MongoDB ID: " + id));
    }

    private static Date toDate(LocalDateTime time) {
        return time == null ? null : Date.from(time.toInstant(ZoneOffset.UTC));
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null : LocalDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
    }
}