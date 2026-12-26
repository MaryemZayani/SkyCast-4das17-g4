package tn.esprit.alerteservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    private String id;

    // Reference vers le service Auth
    private Long utilisateurId;

    // Alerte qui a genere cette notification
    private String alerteId;

    private String canal;
    private LocalDateTime dateEnvoi = LocalDateTime.now();
    private Boolean lue = false;
}
