
package tn.esprit.ville.repository;

import tn.esprit.ville.entity.Pays;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PaysRepository extends MongoRepository<Pays, String> {

    Optional<Pays> findByCodeISO(String codeISO);

}
