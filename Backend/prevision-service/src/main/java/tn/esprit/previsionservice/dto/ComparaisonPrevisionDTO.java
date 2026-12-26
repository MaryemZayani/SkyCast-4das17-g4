package tn.esprit.previsionservice.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class ComparaisonPrevisionDTO {

    @NotNull
    private Double temperatureMesure;

    @NotNull
    private LocalDate dateComparaison;

    @NotNull
    @Positive
    private Long previsionId;
}