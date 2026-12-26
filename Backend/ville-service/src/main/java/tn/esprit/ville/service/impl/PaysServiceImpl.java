
package tn.esprit.ville.service.impl;

import tn.esprit.ville.web.dto.PaysDTO;
import tn.esprit.ville.entity.Pays;
import tn.esprit.ville.exception.ResourceNotFoundException;
import tn.esprit.ville.web.mapper.PaysMapper;
import tn.esprit.ville.repository.PaysRepository;
import tn.esprit.ville.repository.RegionRepository;
import tn.esprit.ville.service.PaysService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaysServiceImpl implements PaysService {

    private static final String PAYS_NOT_FOUND = "Pays introuvable";

    private final PaysRepository paysRepository;
    private final RegionRepository regionRepository;
    private final PaysMapper paysMapper;

    public PaysServiceImpl(
            PaysRepository paysRepository,
            RegionRepository regionRepository,
            PaysMapper paysMapper) {

        this.paysRepository = paysRepository;
        this.regionRepository = regionRepository;
        this.paysMapper = paysMapper;
    }

    @Override
    public PaysDTO ajouterPays(PaysDTO paysDTO) {

        if (paysDTO.getId() != null && !paysDTO.getId().isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du pays doit être généré automatiquement."
            );
        }

        paysRepository.findByCodeISO(paysDTO.getCodeISO())
                .ifPresent(p -> {
                    throw new IllegalArgumentException(
                            "Un pays avec ce code ISO existe déjà."
                    );
                });

        Pays pays = paysMapper.toEntity(paysDTO);
        Pays savedPays = paysRepository.save(pays);

        return paysMapper.toDTO(savedPays);
    }

    @Override
    public List<PaysDTO> getAllPays() {

        return paysRepository.findAll()
                .stream()
                .map(paysMapper::toDTO)
                .toList();
    }

    @Override
    public PaysDTO getPaysById(String id) {

        Pays pays = paysRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                PAYS_NOT_FOUND + " avec l'id : " + id
                        ));

        return paysMapper.toDTO(pays);
    }

    @Override
    public PaysDTO modifierPays(String id, PaysDTO paysDTO) {

        Pays paysExistant = paysRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                PAYS_NOT_FOUND + " avec l'id : " + id
                        ));

        paysRepository.findByCodeISO(paysDTO.getCodeISO())
                .ifPresent(p -> {
                    if (!p.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "Ce code ISO est déjà utilisé par un autre pays."
                        );
                    }
                });

        paysExistant.setNom(paysDTO.getNom());
        paysExistant.setCodeISO(paysDTO.getCodeISO());

        Pays updatedPays = paysRepository.save(paysExistant);

        return paysMapper.toDTO(updatedPays);
    }

    @Override
    public void supprimerPays(String id) {

        Pays pays = paysRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                PAYS_NOT_FOUND + " avec l'id : " + id
                        ));

        if (regionRepository.existsByPaysId(id)) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer ce pays : "
                            + "il possède encore des régions."
            );
        }

        paysRepository.delete(pays);
    }
}
