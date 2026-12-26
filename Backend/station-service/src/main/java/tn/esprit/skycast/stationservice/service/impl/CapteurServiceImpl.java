package tn.esprit.skycast.stationservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.skycast.stationservice.domain.Capteur;
import tn.esprit.skycast.stationservice.repository.CapteurRepository;
import tn.esprit.skycast.stationservice.service.ICapteurService;
import tn.esprit.skycast.stationservice.exception.ResourceNotFoundException;
import tn.esprit.skycast.stationservice.producer.StationProducer;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CapteurServiceImpl implements ICapteurService {

    private final CapteurRepository capteurRepository;
    private final StationProducer stationProducer;

    @Override
    public Capteur addCapteur(Capteur capteur) {

        capteur.setId(null);

        Capteur savedCapteur = capteurRepository.save(capteur);

        String message = "Nouveau capteur créé : "
                + savedCapteur.getId()
                + " | Type : "
                + savedCapteur.getType();

        stationProducer.envoyerNotificationReleve(message);

        return savedCapteur;
    }

    @Override
    public List<Capteur> getAllCapteurs() {
        return capteurRepository.findAll();
    }

    @Override
    public Capteur getCapteurById(Long id) {

        return capteurRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Capteur introuvable"));
    }

    @Override
    public Capteur updateCapteur(Long id, Capteur capteur) {

        Capteur existingCapteur = getCapteurById(id);

        existingCapteur.setType(capteur.getType());
        existingCapteur.setUnite(capteur.getUnite());
        existingCapteur.setActif(capteur.getActif());

        Capteur updatedCapteur = capteurRepository.save(existingCapteur);

        String message = "Capteur modifié : "
                + updatedCapteur.getId()
                + " | Type : "
                + updatedCapteur.getType()
                + " | Actif : "
                + updatedCapteur.getActif();

        stationProducer.envoyerNotificationReleve(message);

        return updatedCapteur;
    }

    @Override
    public void deleteCapteur(Long id) {

        Capteur capteur = getCapteurById(id);

        capteurRepository.delete(capteur);

        String message = "Capteur supprimé : "
                + capteur.getId();

        stationProducer.envoyerNotificationReleve(message);
    }
}