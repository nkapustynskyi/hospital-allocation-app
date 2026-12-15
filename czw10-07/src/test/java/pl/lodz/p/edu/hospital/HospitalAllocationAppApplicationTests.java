package pl.lodz.p.edu.hospital;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HospitalAllocationAppApplicationTests {

    @LocalServerPort
    private int port;

    private RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void createsReadsAndUpdatesUser() {
        String originalLogin = uniqueLogin();
        String updatedLogin = uniqueLogin();
        String id = createPatient(originalLogin);

        assertEquals(originalLogin, get("/api/users/" + id).path("login").asText());
        assertTrue(containsId(get("/api/users"), id));

        post("/api/users/" + id + "/deactivate", HttpStatus.OK);
        assertFalse(get("/api/users/" + id).path("active").asBoolean(true));

        put("/api/users/" + id, patientBody(updatedLogin, "Nowak"));

        JsonNode updated = get("/api/users/" + id);
        assertEquals(id, updated.path("id").asText());
        assertEquals(updatedLogin, updated.path("login").asText());
        assertEquals("Nowak", updated.path("lastName").asText());
        assertFalse(updated.path("active").asBoolean(true));

        JsonNode exactMatch = get("/api/users/search/exact?login={login}", updatedLogin);
        assertEquals(id, exactMatch.path("id").asText());

        String loginFragment = updatedLogin.substring(0, updatedLogin.length() - 4);
        assertTrue(containsId(
                get("/api/users/search/matching?login={login}", loginFragment),
                id
        ));

        post("/api/users/" + id + "/activate", HttpStatus.OK);
        assertTrue(get("/api/users/" + id).path("active").asBoolean());
    }

    @Test
    void createsReadsUpdatesAndDeletesEquipment() {
        String id = createEquipment();
        String path = "/api/equipment/" + id;

        assertEquals("MRI Scanner", get(path).path("name").asText());
        assertTrue(containsId(get("/api/equipment"), id));

        put(path, Map.of("name", "Updated MRI Scanner", "serialNumber", "SN-UPDATED"));
        JsonNode updated = get(path);
        assertEquals("Updated MRI Scanner", updated.path("name").asText());
        assertEquals("SN-UPDATED", updated.path("serialNumber").asText());

        ResponseEntity<Void> deleted = client.delete().uri(path)
                .retrieve()
                .toBodilessEntity();

        assertEquals(HttpStatus.NO_CONTENT, deleted.getStatusCode());
        assertFalse(containsId(get("/api/equipment"), id));
    }

    @Test
    void allocatesEquipmentToActivePatient() {
        String patientId = createPatient(uniqueLogin());
        String equipmentId = createEquipment();

        String reservationId = idOf(create(
                "/api/reservations",
                reservationBody(patientId, equipmentId)
        ));

        JsonNode saved = get("/api/reservations/" + reservationId);
        assertEquals(patientId, saved.path("patient").path("id").asText());
        assertEquals(equipmentId, saved.path("equipment").path("id").asText());

        assertTrue(containsId(
                get("/api/reservations/patient/" + patientId + "/current"),
                reservationId
        ));
    }

    @Test
    void rejectsBlankUserLogin() {
        assertPostError(
                HttpStatus.BAD_REQUEST,
                "/api/users",
                patientBody("", "Kowalski")
        );
    }

    @Test
    void rejectsBlankEquipmentName() {
        assertPostError(
                HttpStatus.BAD_REQUEST,
                "/api/equipment",
                Map.of("name", "", "serialNumber", "SN-TEST")
        );
    }

    @Test
    void rejectsDuplicateUserLogin() {
        String login = uniqueLogin();
        createPatient(login);

        assertPostError(
                HttpStatus.BAD_REQUEST,
                "/api/users",
                patientBody(login, "Nowak")
        );
    }

    @Test
    void rejectsAllocationOfAlreadyReservedEquipment() {
        String firstPatientId = createPatient(uniqueLogin());
        String secondPatientId = createPatient(uniqueLogin());
        String equipmentId = createEquipment();

        create("/api/reservations", reservationBody(firstPatientId, equipmentId));

        assertPostError(
                HttpStatus.CONFLICT,
                "/api/reservations",
                reservationBody(secondPatientId, equipmentId)
        );
    }

    private String createPatient(String login) {
        return idOf(create("/api/users", patientBody(login, "Kowalski")));
    }

    private String createEquipment() {
        return idOf(create("/api/equipment", Map.of(
                "name", "MRI Scanner",
                "serialNumber", "SN-" + UUID.randomUUID()
        )));
    }

    private JsonNode create(String path, Map<String, String> body) {
        ResponseEntity<JsonNode> response = client.post().uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(JsonNode.class);

        return expectBody(HttpStatus.CREATED, response);
    }

    private JsonNode get(String path, Object... uriVariables) {
        ResponseEntity<JsonNode> response = client.get().uri(path, uriVariables)
                .retrieve()
                .toEntity(JsonNode.class);

        return expectBody(HttpStatus.OK, response);
    }

    private void put(String path, Map<String, String> body) {
        ResponseEntity<Void> response = client.put().uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    private void post(String path, HttpStatus expectedStatus) {
        ResponseEntity<Void> response = client.post().uri(path)
                .retrieve()
                .toBodilessEntity();

        assertEquals(expectedStatus, response.getStatusCode());
    }

    private void assertPostError(
            HttpStatus expectedStatus,
            String path,
            Map<String, String> body) {

        RestClientResponseException error = assertThrows(
                RestClientResponseException.class,
                () -> create(path, body)
        );

        assertEquals(expectedStatus, error.getStatusCode());
    }

    private static JsonNode expectBody(
            HttpStatus expectedStatus,
            ResponseEntity<JsonNode> response) {

        assertEquals(expectedStatus, response.getStatusCode());
        JsonNode body = response.getBody();
        assertNotNull(body);
        return body;
    }

    private static Map<String, String> patientBody(String login, String lastName) {
        return Map.of(
                "login", login,
                "role", "PATIENT",
                "firstName", "Jan",
                "lastName", lastName
        );
    }

    private static Map<String, String> reservationBody(
            String patientId, String equipmentId) {

        return Map.of("patientId", patientId, "equipmentId", equipmentId);
    }

    private static String uniqueLogin() {
        return "test_" + UUID.randomUUID();
    }

    private static String idOf(JsonNode json) {
        return UUID.fromString(json.path("id").asText()).toString();
    }

    private static boolean containsId(JsonNode items, String id) {
        assertTrue(items.isArray());

        for (JsonNode item : items) {
            if (id.equals(item.path("id").asText())) {
                return true;
            }
        }

        return false;
    }




        @Test
        void rejectsEndingReservationBeforeStartTime() {
        String patientId = createPatient(uniqueLogin());
        String equipmentId = createEquipment();

        String id = idOf(create("/api/reservations", Map.of(
                "patientId", patientId,
                "equipmentId", equipmentId,
                "startTime", LocalDateTime.now().plusDays(1).toString()
        )));

        String path = "/api/reservations/" + id;

        RestClientResponseException error = assertThrows(
                RestClientResponseException.class,
                () -> post(path + "/end", HttpStatus.OK)
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertTrue(get(path).path("endTime").isNull());
        }

        @Test
        void repeatedEndPreservesOriginalEndTime() {
        String patientId = createPatient(uniqueLogin());
        String equipmentId = createEquipment();

        String id = idOf(create(
                "/api/reservations",
                reservationBody(patientId, equipmentId)
        ));

        String path = "/api/reservations/" + id;

        post(path + "/end", HttpStatus.OK);
        JsonNode originalEndTime = get(path).path("endTime");
        assertTrue(originalEndTime.isTextual());

        post(path + "/end", HttpStatus.OK);
        assertEquals(originalEndTime, get(path).path("endTime"));
        }
}