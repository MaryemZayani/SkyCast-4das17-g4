package tn.esprit.releveservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.releveservice.entities.ResumeJournalier;

import java.time.LocalDate;
import java.util.Optional;

public interface ResumeJournalierRepository extends JpaRepository<ResumeJournalier, Long> {

    Optional<ResumeJournalier> findFirstByStationIdAndJour(Long stationId, LocalDate jour);
}