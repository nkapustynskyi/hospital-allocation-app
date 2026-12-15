
package pl.lodz.p.edu.hospitalweb.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pl.lodz.p.edu.hospitalweb.form.PatientRegistrationForm;
import org.springframework.core.ParameterizedTypeReference;
import pl.lodz.p.edu.hospitalweb.model.ReservationView;
import com.fasterxml.jackson.databind.JsonNode;
import pl.lodz.p.edu.hospitalweb.form.ReservationForm;
import pl.lodz.p.edu.hospitalweb.model.ReservationOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;


@Component
public class HospitalApiClient {
    private final RestClient restClient;

    public HospitalApiClient(@Value("${hospital.api.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }




    public void registerPatient(PatientRegistrationForm form){
        Map<String, String> request = Map.of(
            "login", form.getLogin(),
            "role", "PATIENT",
            "firstName", form.getFirstName(),
            "lastName", form.getLastName()
        );

        restClient.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON).body(request).retrieve().toBodilessEntity();
    }

    public List<ReservationView> getReservations(String login){
        List<ReservationView> reservations = restClient.get().uri(builder -> builder.path("/api/reservations").queryParam("login", "{login}").build(login))
            .retrieve().body(new ParameterizedTypeReference<List<ReservationView>>(){});

        return reservations != null ? reservations : List.of();
    }

    public void endReservation(UUID id){
        restClient.post().uri("/api/reservations/{id}/end", id).retrieve().toBodilessEntity();
    }

    public void deleteReservation(UUID id){
        restClient.delete().uri("/api/reservations/{id}", id).retrieve().toBodilessEntity();
    }



    public List<ReservationOptions.Patient> getActivePatients(){

        JsonNode users = restClient.get().uri("/api/users").retrieve().body(JsonNode.class);

        List<ReservationOptions.Patient> patients = new ArrayList<>();

        if(users == null){
            return patients;
        }

        for(JsonNode user : users){

            boolean isPatient = user.has("firstName") && user.has("lastName");

            if(isPatient && user.path("active").asBoolean()){
                patients.add(new ReservationOptions.Patient(UUID.fromString(user.path("id").asText()),user.path("login").asText()));
            }
        }

        return patients;
    }

    public List<ReservationOptions.Equipment> getEquipment(){

        List<ReservationOptions.Equipment> equipment = restClient.get().uri("/api/equipment").retrieve().body(new ParameterizedTypeReference<List<ReservationOptions.Equipment>>(){});

        return equipment != null ? equipment : List.of();
    }

    public void createReservation(ReservationForm form){

        Map<String, String> request = new HashMap<>();

        request.put("patientId", form.getPatientId().toString());
        request.put("equipmentId", form.getEquipmentId().toString());

        if(form.getStartTime() != null){
            request.put("startTime", form.getStartTime().toString());
        }

        restClient.post().uri("/api/reservations").contentType(MediaType.APPLICATION_JSON).body(request).retrieve().toBodilessEntity();
    }

}
