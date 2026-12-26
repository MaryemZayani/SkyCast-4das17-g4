package tn.esprit.releveservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.releveservice.entities.Releve;

import java.time.LocalDateTime;
import java.util.List;

public interface ReleveRepository extends JpaRepository<Releve, Long> {

    List<Releve> findByStationId(Long stationId);

    List<Releve> findByStationIdAndDateReleveGreaterThanEqualAndDateReleveLessThan(
            Long stationId, LocalDateTime debut, LocalDateTime fin);
}