package tn.esprit.releveservice.services;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.releveservice.client.StationClient;
import tn.esprit.releveservice.client.StationDto;
import tn.esprit.releveservice.entities.Releve;
import tn.esprit.releveservice.entities.ResumeJournalier;
import tn.esprit.releveservice.event.ReleveCreatedEvent;
import tn.esprit.releveservice.producer.ReleveProducer;
import tn.esprit.releveservice.repositories.ReleveRepository;
import tn.esprit.releveservice.repositories.ResumeJournalierRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ReleveServiceImpl implements IReleveService {

    private final ReleveRepository releveRepository;
    private final ResumeJournalierRepository resumeJournalierRepository;
    private final StationClient stationClient;
    private final ReleveProducer releveProducer;

    public ReleveServiceImpl(ReleveRepository releveRepository,
                             ResumeJournalierRepository resumeJournalierRepository,
                             StationClient stationClient,
                             ReleveProducer releveProducer) {
        this.releveRepository = releveRepository;
        this.resumeJournalierRepository = resumeJournalierRepository;
        this.stationClient = stationClient;
        this.releveProducer = releveProducer;
    }

    @Override
    public Releve ajouter(Releve releve) {
        // 1. Synchrone : vérifier la station et récupérer sa ville
        StationDto station = verifierStation(releve.getStationId());

        // 2. Enregistrer dans PostgreSQL
        releve.setId(null);
        releve.setResumeJournalier(resolveResumeJournalier(releve.getResumeJournalier()));
        Releve saved = releveRepository.save(releve);

        // 3. Asynchrone : prévenir Alerte
        envoyerVersAlerte(saved, station.villeId());

        return saved;
    }

    @Override
    public Releve modifier(Long id, Releve releve) {
        Releve existing = consulter(id);
        existing.setDateReleve(releve.getDateReleve());
        existing.setHumidite(releve.getHumidite());
        existing.setVitesseVent(releve.getVitesseVent());
        existing.setTemperature(releve.getTemperature());
        existing.setDirectionVent(releve.getDirectionVent());
        existing.setPression(releve.getPression());
        existing.setStationId(releve.getStationId());
        existing.setResumeJournalier(resolveResumeJournalier(releve.getResumeJournalier()));
        return releveRepository.save(existing);
    }

    @Override
    public void supprimer(Long id) {
        releveRepository.delete(consulter(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Releve consulter(Long id) {
        return releveRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Releve introuvable"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Releve> consulterTous() {
        return releveRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Releve> consulterParStationId(Long stationId) {
        return releveRepository.findByStationId(stationId);
    }

    private void envoyerVersAlerte(Releve releve, String villeId) {
        // Ces noms doivent correspondre au champ "parametre" des règles d'Alerte
        Map<String, Double> mesures = new HashMap<>();
        mesures.put("temperature", releve.getTemperature());
        mesures.put("humidite", releve.getHumidite());
        mesures.put("vent", releve.getVitesseVent());
        mesures.put("pression", releve.getPression());

        try {
            releveProducer.publierReleveCree(new ReleveCreatedEvent(
                    releve.getId(), villeId, releve.getStationId(), mesures));
        } catch (Exception e) {
            // Le relevé reste enregistré même si RabbitMQ est arrêté
            System.err.println("Envoi vers RabbitMQ impossible : " + e.getMessage());
        }
    }

    private StationDto verifierStation(Long stationId) {
        if (stationId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "L'identifiant de la station est obligatoire");
        }
        try {
            return stationClient.getStationById(stationId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Station introuvable : " + stationId);
        } catch (FeignException.Unauthorized | FeignException.Forbidden e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Station refuse l'accès : rôle manquant dans Keycloak");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Impossible de communiquer avec Station Service");
        }
    }

    private ResumeJournalier resolveResumeJournalier(ResumeJournalier resumeJournalier) {
        if (resumeJournalier == null) {
            return null;
        }
        if (resumeJournalier.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le resume journalier doit contenir un id");
        }
        return resumeJournalierRepository.findById(resumeJournalier.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume journalier introuvable"));
    }
}