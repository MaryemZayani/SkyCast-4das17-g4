package tn.esprit.skycast.stationservice.web.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import tn.esprit.skycast.stationservice.domain.EtatStation;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StationDTO {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "La ville est obligatoire")
    private String villeId;

    @NotNull(message = "La latitude est obligatoire")
    @Min(value = -90, message = "Latitude minimale : -90")
    @Max(value = 90, message = "Latitude maximale : 90")
    private Double latitude;

    @NotNull(message = "La longitude est obligatoire")
    @Min(value = -180, message = "Longitude minimale : -180")
    @Max(value = 180, message = "Longitude maximale : 180")
    private Double longitude;

    private Double altitude;

    @NotNull(message = "L'etat est obligatoire")
    private EtatStation etat;
}