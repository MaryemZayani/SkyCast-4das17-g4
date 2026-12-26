package tn.esprit.previsionservice.dto;

import tn.esprit.previsionservice.entities.ConditionMeteo;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class PrevisionDTO {

    @NotNull
    private LocalDate datePrevision;

    @NotNull
    private Double temperatureMin;

    @NotNull
    private Double temperatureMax;

    @NotNull
    private ConditionMeteo condition;

    @NotNull
    @Min(0)
    @Max(100)
    private Double probabilitePluie;

    @NotNull
    @PositiveOrZero
    private Double vitesseVent;

    @NotBlank
    private String villeId;

    @AssertTrue(message = "La température maximale doit être supérieure ou égale à la température minimale")
    public boolean isTemperatureValide() {
        return temperatureMin == null
                || temperatureMax == null
                || temperatureMax >= temperatureMin;
    }
}