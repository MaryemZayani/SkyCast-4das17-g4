
package tn.esprit.ville.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.ville.web.dto.PaysDTO;
import tn.esprit.ville.entity.Pays;

@Component
public class PaysMapper {

    // Entity vers DTO
    public PaysDTO toDTO(Pays pays) {
        return new PaysDTO(
                pays.getId(),
                pays.getNom(),
                pays.getCodeISO()
        );
    }

    // DTO vers Entity
    public Pays toEntity(PaysDTO dto) {
        Pays pays = new Pays();

        pays.setNom(dto.getNom());
        pays.setCodeISO(dto.getCodeISO());

        return pays;
    }
}
