package tn.esprit.alerteservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.alerteservice.model.Alerte;
import tn.esprit.alerteservice.model.StatutAlerte;

import java.util.List;

public interface AlerteRepository extends MongoRepository<Alerte, String> {

    List<Alerte> findByStatut(StatutAlerte statut);

    List<Alerte> findByVilleIdAndStatut(String villeId, StatutAlerte statut);

    boolean existsByRegleIdAndVilleIdAndStatut(String regleId, String villeId, StatutAlerte statut);
}