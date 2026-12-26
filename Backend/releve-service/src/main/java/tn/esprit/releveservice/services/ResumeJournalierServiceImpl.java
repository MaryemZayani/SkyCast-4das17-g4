package tn.esprit.releveservice.services;

import tn.esprit.releveservice.entities.Releve;
import tn.esprit.releveservice.entities.ResumeJournalier;
import tn.esprit.releveservice.repositories.ReleveRepository;
import tn.esprit.releveservice.repositories.ResumeJournalierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.DoubleSummaryStatistics;
import java.util.Objects;
import java.util.function.Function;
import java.util.List;

@Service
@Transactional
public class ResumeJournalierServiceImpl implements IResumeJournalierService {

    private final ResumeJournalierRepository resumeJournalierRepository;
    private final ReleveRepository releveRepository;

    public ResumeJournalierServiceImpl(ResumeJournalierRepository resumeJournalierRepository,
                                       ReleveRepository releveRepository) {
        this.resumeJournalierRepository = resumeJournalierRepository;
        this.releveRepository = releveRepository;
    }

    @Override
    public ResumeJournalier ajouter(ResumeJournalier resumeJournalier) {
        resumeJournalier.setId(null);
        resumeJournalier.setReleves(List.of());
        return resumeJournalierRepository.save(resumeJournalier);
    }

    @Override
    public ResumeJournalier modifier(Long id, ResumeJournalier resumeJournalier) {
        ResumeJournalier existing = consulter(id);
        existing.setStationId(resumeJournalier.getStationId());
        existing.setJour(resumeJournalier.getJour());
        existing.setTempMin(resumeJournalier.getTempMin());
        existing.setTempMax(resumeJournalier.getTempMax());
        existing.setTempMoyenne(resumeJournalier.getTempMoyenne());
        existing.setHumiditeMoyenne(resumeJournalier.getHumiditeMoyenne());
        return resumeJournalierRepository.save(existing);
    }

    @Override
    public void supprimer(Long id) {
        ResumeJournalier resumeJournalier = consulter(id);
        List<Releve> releves = resumeJournalier.getReleves();
        for (Releve releve : releves) {
            releve.setResumeJournalier(null);
        }
        releveRepository.saveAll(releves);
        resumeJournalierRepository.delete(resumeJournalier);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeJournalier consulter(Long id) {
        return resumeJournalierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume journalier introuvable"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeJournalier> consulterTous() {
        return resumeJournalierRepository.findAll();
    }
    @Override
    public ResumeJournalier calculer(Long stationId, LocalDate jour) {
        // 1. Relevés de la station pour ce jour
        List<Releve> releves = releveRepository
                .findByStationIdAndDateReleveGreaterThanEqualAndDateReleveLessThan(
                        stationId, jour.atStartOfDay(), jour.plusDays(1).atStartOfDay());

        if (releves.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Aucun releve pour la station " + stationId + " le " + jour);
        }

        // 2. Calculs (les valeurs vides sont ignorées)
        DoubleSummaryStatistics temp = statistiques(releves, Releve::getTemperature);
        DoubleSummaryStatistics hum = statistiques(releves, Releve::getHumidite);

        // 3. Mettre à jour le résumé existant, ou en créer un
        ResumeJournalier resume = resumeJournalierRepository
                .findFirstByStationIdAndJour(stationId, jour)
                .orElseGet(ResumeJournalier::new);
        resume.setStationId(stationId);
        resume.setJour(jour);
        resume.setTempMin(temp.getCount() == 0 ? null : temp.getMin());
        resume.setTempMax(temp.getCount() == 0 ? null : temp.getMax());
        resume.setTempMoyenne(temp.getCount() == 0 ? null : arrondir(temp.getAverage()));
        resume.setHumiditeMoyenne(hum.getCount() == 0 ? null : arrondir(hum.getAverage()));
        ResumeJournalier saved = resumeJournalierRepository.save(resume);

        // 4. Relier les relevés au résumé
        releves.forEach(releve -> releve.setResumeJournalier(saved));
        releveRepository.saveAll(releves);

        return saved;
    }

    private DoubleSummaryStatistics statistiques(List<Releve> releves,
                                                 Function<Releve, Double> champ) {
        return releves.stream()
                .map(champ)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();
    }

    private Double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
