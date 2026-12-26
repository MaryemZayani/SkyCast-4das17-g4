package tn.esprit.skycast.stationservice.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String villeId;

    private Double latitude;

    private Double longitude;

    private Double altitude;

    @Enumerated(EnumType.STRING)
    private EtatStation etat;

    @OneToMany(mappedBy = "station")
    private List<Capteur> capteurs = new ArrayList<>();
}