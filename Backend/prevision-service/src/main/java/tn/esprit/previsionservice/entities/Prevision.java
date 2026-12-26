package tn.esprit.previsionservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "prevision")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Prevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_prevision", nullable = false)
    private LocalDate datePrevision;

    @Column(name = "temperature_min")
    private Double temperatureMin;

    @Column(name = "temperature_max")
    private Double temperatureMax;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ConditionMeteo condition;

    @Column(name = "probabilite_pluie")
    private Double probabilitePluie;

    @Column(name = "vitesse_vent")
    private Double vitesseVent;

    @Column(name = "ville_id", nullable = false)
    private String villeId;}