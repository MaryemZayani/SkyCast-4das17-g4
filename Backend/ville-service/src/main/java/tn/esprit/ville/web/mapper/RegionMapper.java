
package tn.esprit.ville.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.ville.web.dto.RegionDTO;
import tn.esprit.ville.entity.Region;

@Component
public class RegionMapper {

    // Entity vers DTO
    public RegionDTO toDTO(Region region) {
        return new RegionDTO(
                region.getId(),
                region.getNom(),
                region.getCodeRegion(),
                region.getPaysId()
        );
    }

    // DTO vers Entity
    public Region toEntity(RegionDTO dto) {
        Region region = new Region();

        region.setNom(dto.getNom());
        region.setCodeRegion(dto.getCodeRegion());
        region.setPaysId(dto.getPaysId());

        return region;
    }
}
