package tn.esprit.skycast.stationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skycast.stationservice.domain.Capteur;

public interface CapteurRepository extends JpaRepository<Capteur, Long> {

}