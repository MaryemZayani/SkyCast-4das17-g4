package tn.esprit.alerteservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.event.AlerteCreatedEvent;
import tn.esprit.alerteservice.model.AbonnementAlerte;
import tn.esprit.alerteservice.model.Notification;
import tn.esprit.alerteservice.repository.AbonnementAlerteRepository;
import tn.esprit.alerteservice.repository.NotificationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final AbonnementAlerteRepository abonnementRepository;

    public List<Notification> findByUtilisateur(Long utilisateurId) {
        return repository.findByUtilisateurId(utilisateurId);
    }

    public int notifierAbonnes(AlerteCreatedEvent event) {
        List<AbonnementAlerte> abonnes = abonnementRepository
                .findByVilleIdAndTypeAndActifTrue(event.villeId(), event.type());

        for (AbonnementAlerte abonne : abonnes) {
            Notification n = new Notification();
            n.setUtilisateurId(abonne.getUtilisateurId());
            n.setAlerteId(event.alerteId());
            n.setCanal("IN_APP");
            repository.save(n);
        }
        return abonnes.size();
    }
}