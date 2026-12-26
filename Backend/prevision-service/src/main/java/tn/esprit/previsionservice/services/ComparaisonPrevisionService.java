package tn.esprit.previsionservice.services;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.previsionservice.client.ReleveClient;
import tn.esprit.previsionservice.dto.ReleveResponse;
import tn.esprit.previsionservice.entities.ComparaisonPrevision;
import tn.esprit.previsionservice.entities.Prevision;
import tn.esprit.previsionservice.repositories.ComparaisonPrevisionRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComparaisonPrevisionService {

    private final ComparaisonPrevisionRepository comparaisonRepository;
    private final PrevisionService previsionService;
    private final ReleveClient releveClient;

    public ComparaisonPrevision comparer(Long previsionId, Long stationId) {
        // 1. Retrouver la prévision
        Prevision prevision = previsionService.consulter(previsionId);

        if (comparaisonRepository.existsByPrevisionId(previsionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette prévision possède déjà une comparaison");
        }

        // 2. Demander la température réelle à Relevé, puis calculer l'écart
        ComparaisonPrevision comparaison = new ComparaisonPrevision();
        comparaison.setPrevision(prevision);
        comparaison.setDateComparaison(LocalDate.now());
        comparaison.setTemperatureMesure(
                temperatureReelle(stationId, prevision.getDatePrevision()));
        calculerEcart(comparaison);

        // 3. Enregistrer
        return comparaisonRepository.save(comparaison);
    }

    public List<ComparaisonPrevision> consulterTout() {
        return comparaisonRepository.findAll();
    }

    public ComparaisonPrevision consulter(Long id) {
        return comparaisonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Comparaison introuvable"));
    }

    public ComparaisonPrevision modifier(Long id, ComparaisonPrevision comparaison) {
        ComparaisonPrevision existante = consulter(id);
        existante.setTemperatureMesure(comparaison.getTemperatureMesure());
        existante.setDateComparaison(comparaison.getDateComparaison());
        calculerEcart(existante);
        return comparaisonRepository.save(existante);
    }

    public void supprimer(Long id) {
        comparaisonRepository.delete(consulter(id));
    }

    private void calculerEcart(ComparaisonPrevision comparaison) {
        Prevision prevision = comparaison.getPrevision();
        double moyennePrevue =
                (prevision.getTemperatureMin() + prevision.getTemperatureMax()) / 2;
        comparaison.setEcart(
                Math.abs(comparaison.getTemperatureMesure() - moyennePrevue));
    }

    // Moyenne des températures mesurées par la station ce jour-là
    private double temperatureReelle(Long stationId, LocalDate jour) {
        List<ReleveResponse> releves;
        try {
            releves = releveClient.getRelevesParStation(stationId);
        } catch (FeignException.Unauthorized | FeignException.Forbidden e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "releve-service refuse l'accès : rôle manquant dans Keycloak");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "releve-service est indisponible, réessayez plus tard");
        }

        double moyenne = releves.stream()
                .filter(r -> r.dateReleve() != null && r.temperature() != null)
                .filter(r -> r.dateReleve().toLocalDate().equals(jour))
                .mapToDouble(ReleveResponse::temperature)
                .average()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aucune mesure pour la station " + stationId + " le " + jour));
        return Math.round(moyenne * 100.0) / 100.0;
    }
}