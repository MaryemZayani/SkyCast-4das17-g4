
package tn.esprit.ville.service;

import tn.esprit.ville.entity.NiveauAlerte;
import tn.esprit.ville.web.dto.VilleDTO;
import java.util.List;

public interface VilleService {

    VilleDTO ajouterVille(VilleDTO villeDTO);

    List<VilleDTO> getAllVilles();

    VilleDTO getVilleById(String id);

    List<VilleDTO> getVillesByRegion(String regionId);

    VilleDTO modifierVille(String id, VilleDTO villeDTO);

    void supprimerVille(String id);

    void mettreAJourNiveauAlerte(String id, NiveauAlerte niveau);

    void mettreAJourNbStationsActives(String id, Integer nombre);
}
