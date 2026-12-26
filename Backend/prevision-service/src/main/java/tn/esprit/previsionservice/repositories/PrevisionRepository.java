package tn.esprit.previsionservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.previsionservice.entities.Prevision;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PrevisionRepository extends JpaRepository<Prevision, Long> {

    int deleteByVilleId(String villeId);

    List<Prevision> findByVilleIdAndDatePrevisionBetweenOrderByDatePrevisionAsc(
            String villeId, LocalDate debut, LocalDate fin);
}