package tn.esprit.skycast.stationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skycast.stationservice.domain.EtatStation;
import tn.esprit.skycast.stationservice.domain.Station;

import java.util.List;

public interface StationRepository extends JpaRepository<Station, Long> {

    List<Station> findByVilleId(String villeId);

    long countByVilleIdAndEtat(String villeId, EtatStation etat);
}