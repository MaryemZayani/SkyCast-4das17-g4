package tn.esprit.alerteservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "regles_alerte")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegleAlerte {

    @Id
    private String id;

    @NotNull(message = "Le type est obligatoire")
    private TypeAlerte type;

    @NotBlank(message = "Le parametre est obligatoire (ex: temperature)")
    private String parametre;

    @NotBlank(message = "L'operateur est obligatoire (ex: >, <, >=)")
    private String operateur;

    @NotNull(message = "Le seuil est obligatoire")
    private Double seuil;

    @NotNull(message = "Le niveau d'alerte est obligatoire")
    private NiveauAlerte niveauAlerte;

    private Boolean actif = true;
}
