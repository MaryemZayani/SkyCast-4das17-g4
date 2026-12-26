package tn.esprit.alerteservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.alerteservice.model.Notification;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByUtilisateurId(Long utilisateurId);
}
