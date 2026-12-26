
package tn.esprit.ville.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.ville.web.dto.VilleDTO;
import tn.esprit.ville.entity.Ville;

@Component
public class VilleMapper {

    // Entity vers DTO
    public VilleDTO toDTO(Ville ville) {
        VilleDTO dto = new VilleDTO(
                ville.getId(),
                ville.getNom(),
                ville.getCodePostal(),
                ville.getLatitude(),
                ville.getLongitude(),
                ville.getFuseauHoraire(),
                ville.getPopulation(),
                ville.getRegionId()
        );

        dto.setNiveauAlerte(ville.getNiveauAlerte());
        dto.setNbStationsActives(ville.getNbStationsActives());

        return dto;
    }

    // DTO vers Entity
    public Ville toEntity(VilleDTO dto) {
        Ville ville = new Ville();

        ville.setNom(dto.getNom());
        ville.setCodePostal(dto.getCodePostal());
        ville.setLatitude(dto.getLatitude());
        ville.setLongitude(dto.getLongitude());
        ville.setFuseauHoraire(dto.getFuseauHoraire());
        ville.setPopulation(dto.getPopulation());
        ville.setRegionId(dto.getRegionId());

        return ville;
    }
}
