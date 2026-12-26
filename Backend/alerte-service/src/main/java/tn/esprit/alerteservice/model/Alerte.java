package tn.esprit.alerteservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "alertes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alerte {

    @Id
    private String id;

    @NotNull(message = "Le type est obligatoire")
    private TypeAlerte type;

    @NotNull(message = "Le niveau est obligatoire")
    private NiveauAlerte niveau;

    private StatutAlerte statut = StatutAlerte.ACTIVE;

    @NotBlank(message = "Le message est obligatoire")
    private String message;

    // References vers les autres services (pas de cle etrangere)
    // villeId = id texte de ville-service (MongoDB)
    @NotBlank(message = "villeId est obligatoire")
    private String villeId;
    private Long stationId;

    // Regle qui a declenche l'alerte (null si alerte creee manuellement)
    private String regleId;

    private LocalDateTime dateDebut = LocalDateTime.now();
    private LocalDateTime dateFin;
}