package tn.esprit.alerteservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.client.VilleClient;
import tn.esprit.alerteservice.dto.AbonnementDetailsDto;
import tn.esprit.alerteservice.exception.ConflictException;
import tn.esprit.alerteservice.exception.ResourceNotFoundException;
import tn.esprit.alerteservice.model.AbonnementAlerte;
import tn.esprit.alerteservice.repository.AbonnementAlerteRepository;
import tn.esprit.alerteservice.repository.RegleAlerteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonnementAlerteService {

    private final AbonnementAlerteRepository repository;
    private final RegleAlerteRepository regleRepository;
    private final ReferenceValidator referenceValidator;
    private final VilleClient villeClient;

    public List<AbonnementAlerte> findAll(Long utilisateurId, String villeId) {
        return repository.findAll().stream()
                .filter(a -> utilisateurId == null || utilisateurId.equals(a.getUtilisateurId()))
                .filter(a -> villeId == null || villeId.equals(a.getVilleId()))
                .toList();
    }

    public AbonnementAlerte findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Abonnement introuvable : " + id));
    }

    // Un abonnement enrichi : 1 appel Feign (ville)
    public AbonnementDetailsDto findDetails(String id) {
        AbonnementAlerte abonnement = findById(id);
        return new AbonnementDetailsDto(
                abonnement,
                null, // utilisateur gere par Keycloak : pas d'appel a auth-service
                villeClient.getVille(abonnement.getVilleId()));
    }

    public AbonnementAlerte create(AbonnementAlerte abonnement) {
        // R1 et R2 : appels SYNCHRONES (Feign), 404 si introuvable
        referenceValidator.verifierUtilisateur(abonnement.getUtilisateurId());
        referenceValidator.verifierVille(abonnement.getVilleId());

        // R3 : il faut une règle active pour ce type d'alerte
        if (!regleRepository.existsByTypeAndActifTrue(abonnement.getType())) {
            throw new ConflictException("Aucune regle active pour le type " + abonnement.getType());
        }

        // R4 : un seul abonnement par (utilisateur, ville, type)
        if (repository.existsByUtilisateurIdAndVilleIdAndType(
                abonnement.getUtilisateurId(), abonnement.getVilleId(), abonnement.getType())) {
            throw new ConflictException("L'utilisateur est deja abonne a ce type d'alerte pour cette ville");
        }

        abonnement.setId(null);
        return repository.save(abonnement);
    }

    public AbonnementAlerte update(String id, Boolean actif) {
        AbonnementAlerte existant = findById(id);
        if (actif != null) {
            existant.setActif(actif);
        }
        return repository.save(existant);
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Abonnement introuvable : " + id);
        }
        repository.deleteById(id);
    }

    // Appelé par VilleConsumer (ville supprimée, asynchrone)
    public void supprimerParVille(String villeId) {
        repository.deleteByVilleId(villeId);
    }
}