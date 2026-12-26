package tn.esprit.releveservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StationDto(Long id, String nom, String villeId) {
}