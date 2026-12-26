package tn.esprit.alerteservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "abonnements_alerte")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AbonnementAlerte {

    @Id
    private String id;

    @NotNull(message = "utilisateurId est obligatoire")
    private Long utilisateurId;

    @NotBlank(message = "villeId est obligatoire")
    private String villeId;

    @NotNull(message = "Le type est obligatoire")
    private TypeAlerte type;

    private Boolean actif = true;
}