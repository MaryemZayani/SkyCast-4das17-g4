package tn.esprit.alerteservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.alerteservice.model.AbonnementAlerte;
import tn.esprit.alerteservice.model.TypeAlerte;

import java.util.List;

public interface AbonnementAlerteRepository extends MongoRepository<AbonnementAlerte, String> {

    boolean existsByUtilisateurIdAndVilleIdAndType(Long utilisateurId, String villeId, TypeAlerte type);

    List<AbonnementAlerte> findByVilleIdAndTypeAndActifTrue(String villeId, TypeAlerte type);

    void deleteByVilleId(String villeId);
}