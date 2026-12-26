package tn.esprit.releveservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resume_journalier")
public class ResumeJournalier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long stationId;
    private LocalDate jour;
    private Double tempMin;
    private Double tempMax;
    private Double tempMoyenne;
    private Double humiditeMoyenne;

    @OneToMany(mappedBy = "resumeJournalier")
    @JsonIgnore
    private List<Releve> releves = new ArrayList<>();

    public ResumeJournalier() {
    }

    public ResumeJournalier(Long id, Long stationId, LocalDate jour, Double tempMin, Double tempMax,
                            Double tempMoyenne, Double humiditeMoyenne, List<Releve> releves) {
        this.id = id;
        this.stationId = stationId;
        this.jour = jour;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.tempMoyenne = tempMoyenne;
        this.humiditeMoyenne = humiditeMoyenne;
        setReleves(releves);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public LocalDate getJour() {
        return jour;
    }

    public void setJour(LocalDate jour) {
        this.jour = jour;
    }

    public Double getTempMin() {
        return tempMin;
    }

    public void setTempMin(Double tempMin) {
        this.tempMin = tempMin;
    }

    public Double getTempMax() {
        return tempMax;
    }

    public void setTempMax(Double tempMax) {
        this.tempMax = tempMax;
    }

    public Double getTempMoyenne() {
        return tempMoyenne;
    }

    public void setTempMoyenne(Double tempMoyenne) {
        this.tempMoyenne = tempMoyenne;
    }

    public Double getHumiditeMoyenne() {
        return humiditeMoyenne;
    }

    public void setHumiditeMoyenne(Double humiditeMoyenne) {
        this.humiditeMoyenne = humiditeMoyenne;
    }

    public List<Releve> getReleves() {
        return releves;
    }

    public void setReleves(List<Releve> releves) {
        this.releves = releves == null ? new ArrayList<>() : releves;
    }
}
