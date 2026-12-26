package tn.esprit.alerteservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.esprit.alerteservice.client.AuthClient;
import tn.esprit.alerteservice.client.VilleClient;

/** Validations SYNCHRONES (OpenFeign). Les erreurs 404, 502 et 503 sont traduites par GlobalExceptionHandler. */
@Component
@RequiredArgsConstructor
public class ReferenceValidator {

    private final VilleClient villeClient;
    private final AuthClient authClient;

    @Value("${skycast.validation.ville:true}")
    private boolean validerVille;

    // false : les comptes sont dans Keycloak, il n'y a pas de auth-service
    @Value("${skycast.validation.utilisateur:false}")
    private boolean validerUtilisateur;

    public void verifierVille(String villeId) {
        if (validerVille) {
            villeClient.getVille(villeId);
        }
    }

    public void verifierUtilisateur(Long utilisateurId) {
        if (validerUtilisateur) {
            authClient.getUtilisateur(utilisateurId);
        }
    }
}