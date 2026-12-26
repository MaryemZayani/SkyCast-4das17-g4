
package tn.esprit.ville.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "villes")
public class Ville {

    @Id
    private String id;

    private String nom;

    private String codePostal;

    private Double latitude;

    private Double longitude;

    private String fuseauHoraire;

    private Integer population;

    private String regionId;

    // Mis à jour par AlerteConsumer
    private NiveauAlerte niveauAlerte = NiveauAlerte.VERT;

    // Mis à jour par StationConsumer
    private Integer nbStationsActives = 0;
}
