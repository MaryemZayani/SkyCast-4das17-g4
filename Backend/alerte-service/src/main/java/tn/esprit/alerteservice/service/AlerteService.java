package tn.esprit.alerteservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.event.AlerteCreatedEvent;
import tn.esprit.alerteservice.exception.BadRequestException;
import tn.esprit.alerteservice.exception.ResourceNotFoundException;
import tn.esprit.alerteservice.model.Alerte;
import tn.esprit.alerteservice.model.NiveauAlerte;
import tn.esprit.alerteservice.model.RegleAlerte;
import tn.esprit.alerteservice.model.StatutAlerte;
import tn.esprit.alerteservice.producer.AlerteProducer;
import tn.esprit.alerteservice.producer.AlerteVilleProducer;
import tn.esprit.alerteservice.repository.AlerteRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlerteService {

    private final AlerteRepository repository;
    private final AlerteProducer alerteProducer;
    private final AlerteVilleProducer alerteVilleProducer;
    private final ReferenceValidator referenceValidator;

    public List<Alerte> findAll() {
        return repository.findAll();
    }

    public List<Alerte> findActives() {
        return repository.findByStatut(StatutAlerte.ACTIVE);
    }

    public Alerte findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerte introuvable : " + id));
    }

    public Alerte create(Alerte alerte) {
        // R5 : la date de début ne peut pas être dans le futur
        if (alerte.getDateDebut() != null && alerte.getDateDebut().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("dateDebut ne peut pas etre dans le futur");
        }
        referenceValidator.verifierVille(alerte.getVilleId());   // synchrone (Feign) : 404 si introuvable
        return enregistrerEtPublier(alerte);
    }

    // Via un relevé ou une prévision (consumer)
    public Alerte creerDepuisRegle(RegleAlerte regle, String villeId, Long stationId, String message) {
        Alerte alerte = new Alerte();
        alerte.setType(regle.getType());
        alerte.setNiveau(regle.getNiveauAlerte());
        alerte.setMessage(message);
        alerte.setVilleId(villeId);
        alerte.setStationId(stationId);
        alerte.setRegleId(regle.getId());
        return enregistrerEtPublier(alerte);
    }

    private Alerte enregistrerEtPublier(Alerte alerte) {
        alerte.setId(null);
        if (alerte.getStatut() == null) {
            alerte.setStatut(StatutAlerte.ACTIVE);
        }
        if (alerte.getDateDebut() == null) {
            alerte.setDateDebut(LocalDateTime.now());
        }

        Alerte saved = repository.save(alerte);

        // 1) ALERTE_CREATED : notifier les abonnés
        try {
            alerteProducer.publierAlerteCreee(new AlerteCreatedEvent(
                    saved.getId(), saved.getType(), saved.getNiveau(),
                    saved.getVilleId(), saved.getMessage()));
        } catch (Exception e) {
            System.err.println("RabbitMQ indisponible : " + e.getMessage());
        }

        // 2) Niveau de la ville pour ville-service
        publierNiveauVille(saved.getVilleId());
        return saved;
    }

    public Alerte update(String id, Alerte data) {
        Alerte existante = findById(id);
        String ancienneVille = existante.getVilleId();

        existante.setType(data.getType());
        existante.setNiveau(data.getNiveau());
        existante.setStatut(data.getStatut() != null ? data.getStatut() : existante.getStatut());
        existante.setMessage(data.getMessage());
        existante.setVilleId(data.getVilleId());
        existante.setStationId(data.getStationId());
        existante.setDateFin(data.getDateFin());
        if (existante.getStatut() == StatutAlerte.TERMINEE && existante.getDateFin() == null) {
            existante.setDateFin(LocalDateTime.now());
        }
        Alerte saved = repository.save(existante);

        publierNiveauVille(saved.getVilleId());
        // si l'alerte a changé de ville, recalculer aussi l'ancienne
        if (ancienneVille != null && !ancienneVille.equals(saved.getVilleId())) {
            publierNiveauVille(ancienneVille);
        }
        return saved;
    }

    public void delete(String id) {
        Alerte existante = findById(id);
        repository.deleteById(id);
        publierNiveauVille(existante.getVilleId());
    }

    // Niveau le plus grave des alertes ACTIVES de la ville, VERT s'il n'y en a plus
    private void publierNiveauVille(String villeId) {
        if (villeId == null) {
            return;
        }
        try {
            NiveauAlerte niveau = repository.findByVilleIdAndStatut(villeId, StatutAlerte.ACTIVE).stream()
                    .map(Alerte::getNiveau)
                    .max(Comparator.naturalOrder())   // VERT < JAUNE < ORANGE < ROUGE
                    .orElse(NiveauAlerte.VERT);
            alerteVilleProducer.publierNiveau(villeId, niveau);
        } catch (Exception e) {
            System.err.println("RabbitMQ indisponible (niveau ville) : " + e.getMessage());
        }
    }
}