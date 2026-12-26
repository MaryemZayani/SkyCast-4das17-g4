
package tn.esprit.ville.repository;

import tn.esprit.ville.entity.Ville;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VilleRepository extends MongoRepository<Ville, String> {

    List<Ville> findByRegionId(String regionId);
    boolean existsByRegionId(String regionId);

}
