package tn.esprit.ville.web.dto;

// Station reçue de station-service : mêmes noms que les clés du JSON
public record StationResponse(
        Long id,
        String nom,
        String villeId
) {
}
