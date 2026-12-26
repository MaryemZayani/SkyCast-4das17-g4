package tn.esprit.alerteservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.event.ReleveCreatedEvent;
import tn.esprit.alerteservice.model.RegleAlerte;
import tn.esprit.alerteservice.model.StatutAlerte;
import tn.esprit.alerteservice.repository.AlerteRepository;
import tn.esprit.alerteservice.repository.RegleAlerteRepository;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EvaluationRegleService {

    private final RegleAlerteRepository regleRepository;
    private final AlerteRepository alerteRepository;
    private final AlerteService alerteService;

    public void evaluer(ReleveCreatedEvent releve) {
        if (releve.mesures() == null || releve.villeId() == null) {
            return;
        }

        Map<String, Double> mesures = new HashMap<>();
        releve.mesures().forEach((k, v) -> {
            if (k != null && v != null) mesures.put(k.toLowerCase(), v);
        });

        for (RegleAlerte regle : regleRepository.findByActifTrue()) {
            Double valeur = mesures.get(regle.getParametre().toLowerCase());
            if (valeur == null || !seuilDepasse(valeur, regle.getOperateur(), regle.getSeuil())) {
                continue;
            }
            if (alerteRepository.existsByRegleIdAndVilleIdAndStatut(
                    regle.getId(), releve.villeId(), StatutAlerte.ACTIVE)) {
                continue;
            }

            String message = regle.getType() + " : " + regle.getParametre() + " = " + valeur
                    + " (" + regle.getOperateur() + " " + regle.getSeuil() + ")";
            alerteService.creerDepuisRegle(regle, releve.villeId(), releve.stationId(), message);
        }
    }

    private boolean seuilDepasse(double valeur, String operateur, double seuil) {
        return switch (operateur.trim()) {
            case ">" -> valeur > seuil;
            case ">=" -> valeur >= seuil;
            case "<" -> valeur < seuil;
            case "<=" -> valeur <= seuil;
            case "=", "==" -> valeur == seuil;
            default -> false;
        };
    }
}