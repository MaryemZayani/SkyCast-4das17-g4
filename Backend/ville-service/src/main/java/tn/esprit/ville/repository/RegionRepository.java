
package tn.esprit.ville.repository;

import tn.esprit.ville.entity.Region;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RegionRepository extends MongoRepository<Region, String> {

    List<Region> findByPaysId(String paysId);
    boolean existsByPaysId(String paysId);

}
