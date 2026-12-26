
package tn.esprit.ville.service.impl;

import tn.esprit.ville.entity.Region;
import tn.esprit.ville.web.dto.RegionDTO;
import tn.esprit.ville.repository.RegionRepository;
import tn.esprit.ville.repository.PaysRepository;
import tn.esprit.ville.repository.VilleRepository;
import tn.esprit.ville.exception.ResourceNotFoundException;
import tn.esprit.ville.web.mapper.RegionMapper;
import tn.esprit.ville.service.RegionService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegionServiceImpl implements RegionService {

    private static final String REGION_NOT_FOUND = "Région introuvable";
    private static final String PAYS_NOT_FOUND = "Pays introuvable";

    private final RegionRepository regionRepository;
    private final PaysRepository paysRepository;
    private final VilleRepository villeRepository;
    private final RegionMapper regionMapper;

    public RegionServiceImpl(
            RegionRepository regionRepository,
            PaysRepository paysRepository,
            VilleRepository villeRepository,
            RegionMapper regionMapper) {

        this.regionRepository = regionRepository;
        this.paysRepository = paysRepository;
        this.villeRepository = villeRepository;
        this.regionMapper = regionMapper;
    }

    // Vérifier l'existence du pays associé
    private void verifierPays(String paysId) {

        if (paysId == null || paysId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du pays est obligatoire."
            );
        }

        paysRepository.findById(paysId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                PAYS_NOT_FOUND + " avec l'id : " + paysId
                        ));
    }

    @Override
    public RegionDTO ajouterRegion(RegionDTO regionDTO) {

        // Vérifier que l'ID n'est pas fourni
        if (regionDTO.getId() != null && !regionDTO.getId().isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de la région doit être généré automatiquement."
            );
        }

        // Vérifier que le pays existe
        verifierPays(regionDTO.getPaysId());

        Region region = regionMapper.toEntity(regionDTO);
        Region savedRegion = regionRepository.save(region);

        return regionMapper.toDTO(savedRegion);
    }

    @Override
    public List<RegionDTO> getAllRegions() {

        return regionRepository.findAll()
                .stream()
                .map(regionMapper::toDTO)
                .toList();
    }

    @Override
    public RegionDTO getRegionById(String id) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                REGION_NOT_FOUND + " avec l'id : " + id
                        ));

        return regionMapper.toDTO(region);
    }

    @Override
    public List<RegionDTO> getRegionsByPays(String paysId) {

        // Vérifier que le pays existe
        verifierPays(paysId);

        return regionRepository.findByPaysId(paysId)
                .stream()
                .map(regionMapper::toDTO)
                .toList();
    }

    @Override
    public RegionDTO modifierRegion(String id, RegionDTO regionDTO) {

        Region regionExistante = regionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                REGION_NOT_FOUND + " avec l'id : " + id
                        ));

        // Vérifier que le nouveau pays existe
        verifierPays(regionDTO.getPaysId());

        regionExistante.setNom(regionDTO.getNom());
        regionExistante.setCodeRegion(regionDTO.getCodeRegion());
        regionExistante.setPaysId(regionDTO.getPaysId());

        Region updatedRegion = regionRepository.save(regionExistante);

        return regionMapper.toDTO(updatedRegion);
    }

    @Override
    public void supprimerRegion(String id) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                REGION_NOT_FOUND + " avec l'id : " + id
                        ));

        // Empêcher la suppression si des villes existent
        if (villeRepository.existsByRegionId(id)) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer cette région : "
                            + "elle possède encore des villes."
            );
        }

        regionRepository.delete(region);
    }
}
