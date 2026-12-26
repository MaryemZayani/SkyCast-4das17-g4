package tn.esprit.previsionservice.repositories;

import tn.esprit.previsionservice.entities.ComparaisonPrevision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComparaisonPrevisionRepository extends JpaRepository<ComparaisonPrevision, Long> {
    boolean existsByPrevisionId(Long previsionId);
    void deleteByPrevisionVilleId(String villeId);
}
