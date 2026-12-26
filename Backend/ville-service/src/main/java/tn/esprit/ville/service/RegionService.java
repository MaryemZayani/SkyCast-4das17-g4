
package tn.esprit.ville.service;

import tn.esprit.ville.web.dto.RegionDTO;
import java.util.List;

public interface RegionService {

    RegionDTO ajouterRegion(RegionDTO regionDTO);

    List<RegionDTO> getAllRegions();

    RegionDTO getRegionById(String id);

    List<RegionDTO> getRegionsByPays(String paysId);

    RegionDTO modifierRegion(String id, RegionDTO regionDTO);

    void supprimerRegion(String id);
}
