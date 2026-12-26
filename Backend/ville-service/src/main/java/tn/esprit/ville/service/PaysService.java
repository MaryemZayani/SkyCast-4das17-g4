
package tn.esprit.ville.service;

import tn.esprit.ville.web.dto.PaysDTO;
import java.util.List;

public interface PaysService {

    PaysDTO ajouterPays(PaysDTO paysDTO);

    List<PaysDTO> getAllPays();

    PaysDTO getPaysById(String id);

    PaysDTO modifierPays(String id, PaysDTO paysDTO);

    void supprimerPays(String id);
}