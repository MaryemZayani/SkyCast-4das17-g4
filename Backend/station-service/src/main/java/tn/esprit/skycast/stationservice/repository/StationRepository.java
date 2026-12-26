package tn.esprit.skycast.stationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skycast.stationservice.domain.Station;

public interface StationRepository extends JpaRepository<Station, Long> {

}