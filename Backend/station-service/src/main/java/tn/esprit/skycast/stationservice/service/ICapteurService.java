package tn.esprit.skycast.stationservice.service;

import tn.esprit.skycast.stationservice.domain.Capteur;
import java.util.List;

public interface ICapteurService {

    Capteur addCapteur(Capteur capteur);

    List<Capteur> getAllCapteurs();

    Capteur getCapteurById(Long id);

    Capteur updateCapteur(Long id, Capteur capteur);

    void deleteCapteur(Long id);
}