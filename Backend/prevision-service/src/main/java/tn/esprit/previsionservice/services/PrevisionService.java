package tn.esprit.previsionservice.services;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.previsionservice.client.VilleClient;
import tn.esprit.previsionservice.entities.Prevision;
import tn.esprit.previsionservice.event.PrevisionEvent;
import tn.esprit.previsionservice.producer.PrevisionProducer;
import tn.esprit.previsionservice.repositories.ComparaisonPrevisionRepository;
import tn.esprit.previsionservice.repositories.PrevisionRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PrevisionService {

    private final PrevisionRepository previsionRepository;
    private final ComparaisonPrevisionRepository comparaisonRepository;
    private final PrevisionProducer previsionProducer;
    private final VilleClient villeClient;

    public Prevision ajouter(Prevision prevision) {
        verifierVille(prevision.getVilleId());
        prevision.setId(null);
        Prevision enregistree = previsionRepository.save(prevision);
        envoyerVersAlerte(enregistree);
        return enregistree;
    }

    public List<Prevision> consulterTout() {
        return previsionRepository.findAll();
    }

    public Prevision consulter(Long id) {
        return previsionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Prévision introuvable"));
    }

    // Aujourd'hui + les 6 jours suivants
    public List<Prevision> consulterSeptJours(String villeId) {
        LocalDate aujourdhui = LocalDate.now();
        return previsionRepository
                .findByVilleIdAndDatePrevisionBetweenOrderByDatePrevisionAsc(
                        villeId, aujourdhui, aujourdhui.plusDays(6));
    }

    public Prevision modifier(Long id, Prevision prevision) {
        Prevision existante = consulter(id);
        verifierVille(prevision.getVilleId());

        existante.setDatePrevision(prevision.getDatePrevision());
        existante.setTemperatureMin(prevision.getTemperatureMin());
        existante.setTemperatureMax(prevision.getTemperatureMax());
        existante.setCondition(prevision.getCondition());
        existante.setProbabilitePluie(prevision.getProbabilitePluie());
        existante.setVitesseVent(prevision.getVitesseVent());
        existante.setVilleId(prevision.getVilleId());

        Prevision enregistree = previsionRepository.save(existante);
        envoyerVersAlerte(enregistree);
        return enregistree;
    }

    public void supprimer(Long id) {
        Prevision prevision = consulter(id);
        if (comparaisonRepository.existsByPrevisionId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette prévision possède une comparaison");
        }
        previsionRepository.delete(prevision);
    }

    // Appelée par VilleConsumer quand une ville est supprimée
    @Transactional
    public int supprimerParVille(String villeId) {
        comparaisonRepository.deleteByPrevisionVilleId(villeId);
        return previsionRepository.deleteByVilleId(villeId);
    }

    // Asynchrone (RabbitMQ) : prévenir Alerte
    private void envoyerVersAlerte(Prevision prevision) {
        Map<String, Double> mesures = new HashMap<>();
        mesures.put("temperatureMin", prevision.getTemperatureMin());
        mesures.put("temperatureMax", prevision.getTemperatureMax());
        mesures.put("probabilitePluie", prevision.getProbabilitePluie());
        mesures.put("vitesseVent", prevision.getVitesseVent());

        try {
            previsionProducer.envoyerNotification(new PrevisionEvent(
                    prevision.getId(), prevision.getVilleId(), mesures));
        } catch (AmqpException e) {
            // La prévision reste enregistrée même si RabbitMQ est arrêté
            System.err.println("Envoi vers Alerte impossible : " + e.getMessage());
        }
    }

    // Synchrone (OpenFeign) : la ville existe-t-elle ?
    private void verifierVille(String villeId) {
        try {
            villeClient.getVilleById(villeId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Ville introuvable : " + villeId);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "ville-service est indisponible, réessayez plus tard");
        }
    }
}