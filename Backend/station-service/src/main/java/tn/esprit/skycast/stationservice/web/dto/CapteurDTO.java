package tn.esprit.skycast.stationservice.web.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import tn.esprit.skycast.stationservice.domain.TypeCapteur;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CapteurDTO {

    private Long id;

    @NotNull(message = "Le type est obligatoire")
    private TypeCapteur type;

    @NotBlank(message = "L'unite est obligatoire")
    private String unite;

    @NotNull(message = "L'etat actif est obligatoire")
    private Boolean actif;

    @NotNull(message = "La station est obligatoire")
    @Positive(message = "L'identifiant de la station doit etre positif")
    private Long stationId;
}