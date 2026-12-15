package pl.lodz.p.edu.hospitalweb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;


public class ReservationOptions {
    public record Patient(UUID id, String login){}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Equipment(UUID id, String name){}
}



