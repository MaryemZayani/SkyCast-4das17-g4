package tn.esprit.previsionservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "comparaison_prevision")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ComparaisonPrevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "temperature_mesure")
    private Double temperatureMesure;

    private Double ecart;

    @Column(name = "date_comparaison")
    private LocalDate dateComparaison;

    @OneToOne(optional = false)
    @JoinColumn(name = "prevision_id",
            nullable = false, unique = true)
    private Prevision prevision;
}