package tn.esprit.alerteservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.alerteservice.model.RegleAlerte;
import tn.esprit.alerteservice.model.TypeAlerte;

import java.util.List;

public interface RegleAlerteRepository extends MongoRepository<RegleAlerte, String> {

    List<RegleAlerte> findByActifTrue();

    boolean existsByTypeAndActifTrue(TypeAlerte type);
}