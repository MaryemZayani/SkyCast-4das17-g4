package tn.esprit.releveservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "releve")
public class Releve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateReleve;
    private Double humidite;
    private Double vitesseVent;
    private Double temperature;
    private Double directionVent;
    private Double pression;

    @NotNull
    @jakarta.persistence.Column(nullable = false)
    private Long stationId;

    @ManyToOne
    @JoinColumn(name = "resume_journalier_id")
    @JsonIgnoreProperties("releves")
    private ResumeJournalier resumeJournalier;

    public Releve() {
    }

    public Releve(Long id, LocalDateTime dateReleve, Double humidite, Double vitesseVent,
                  Double temperature, Double directionVent, Double pression, Long stationId,
                  ResumeJournalier resumeJournalier) {
        this.id = id;
        this.dateReleve = dateReleve;
        this.humidite = humidite;
        this.vitesseVent = vitesseVent;
        this.temperature = temperature;
        this.directionVent = directionVent;
        this.pression = pression;
        this.stationId = stationId;
        this.resumeJournalier = resumeJournalier;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateReleve() {
        return dateReleve;
    }

    public void setDateReleve(LocalDateTime dateReleve) {
        this.dateReleve = dateReleve;
    }

    public Double getHumidite() {
        return humidite;
    }

    public void setHumidite(Double humidite) {
        this.humidite = humidite;
    }

    public Double getVitesseVent() {
        return vitesseVent;
    }

    public void setVitesseVent(Double vitesseVent) {
        this.vitesseVent = vitesseVent;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getDirectionVent() {
        return directionVent;
    }

    public void setDirectionVent(Double directionVent) {
        this.directionVent = directionVent;
    }

    public Double getPression() {
        return pression;
    }

    public void setPression(Double pression) {
        this.pression = pression;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public ResumeJournalier getResumeJournalier() {
        return resumeJournalier;
    }

    public void setResumeJournalier(ResumeJournalier resumeJournalier) {
        this.resumeJournalier = resumeJournalier;
    }
}
