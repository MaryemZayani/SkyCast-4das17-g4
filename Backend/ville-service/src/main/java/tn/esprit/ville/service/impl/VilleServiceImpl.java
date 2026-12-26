
package tn.esprit.ville.service.impl;

import tn.esprit.ville.entity.NiveauAlerte;
import tn.esprit.ville.entity.Ville;
import tn.esprit.ville.web.dto.VilleDTO;
import tn.esprit.ville.exception.ConflictException;
import tn.esprit.ville.exception.ResourceNotFoundException;
import tn.esprit.ville.feignClient.StationClient;
import tn.esprit.ville.web.mapper.VilleMapper;
import tn.esprit.ville.repository.VilleRepository;
import tn.esprit.ville.repository.RegionRepository;
import tn.esprit.ville.service.VilleService;
import tn.esprit.ville.producer.VilleMessageProducer;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VilleServiceImpl implements VilleService {

    private static final String VILLE_NOT_FOUND = "Ville introuvable";
    private static final String REGION_NOT_FOUND = "Région introuvable";

    private final VilleRepository villeRepository;
    private final RegionRepository regionRepository;
    private final VilleMapper villeMapper;
    private final VilleMessageProducer villeMessageProducer;
    private final StationClient stationClient;

    public VilleServiceImpl(
            VilleRepository villeRepository,
            RegionRepository regionRepository,
            VilleMapper villeMapper,
            VilleMessageProducer villeMessageProducer,
            StationClient stationClient) {

        this.villeRepository = villeRepository;
        this.regionRepository = regionRepository;
        this.villeMapper = villeMapper;
        this.villeMessageProducer = villeMessageProducer;
        this.stationClient = stationClient;
    }

    // Vérifier l'existence de la région associée
    private void verifierRegion(String regionId) {

        if (regionId == null || regionId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de la région est obligatoire."
            );
        }

        regionRepository.findById(regionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                REGION_NOT_FOUND + " avec l'id : " + regionId
                        ));
    }

    @Override
    public VilleDTO ajouterVille(VilleDTO villeDTO) {

        // Vérifier que l'ID n'est pas fourni
        if (villeDTO.getId() != null && !villeDTO.getId().isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de la ville doit être généré automatiquement."
            );
        }

        // Vérifier que la région existe
        verifierRegion(villeDTO.getRegionId());

        Ville ville = villeMapper.toEntity(villeDTO);
        Ville savedVille = villeRepository.save(ville);

        // Informer station-service et prevision-service via RabbitMQ
        String message = "AJOUT;" + savedVille.getId() + ";" + savedVille.getNom();
        villeMessageProducer.envoyerNotification(message);

        return villeMapper.toDTO(savedVille);
    }

    @Override
    public List<VilleDTO> getAllVilles() {

        return villeRepository.findAll()
                .stream()
                .map(villeMapper::toDTO)
                .toList();
    }

    @Override
    public VilleDTO getVilleById(String id) {

        Ville ville = villeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VILLE_NOT_FOUND + " avec l'id : " + id
                        ));

        return villeMapper.toDTO(ville);
    }

    @Override
    public List<VilleDTO> getVillesByRegion(String regionId) {

        // Vérifier que la région existe
        verifierRegion(regionId);

        return villeRepository.findByRegionId(regionId)
                .stream()
                .map(villeMapper::toDTO)
                .toList();
    }

    @Override
    public VilleDTO modifierVille(String id, VilleDTO villeDTO) {

        Ville villeExistante = villeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VILLE_NOT_FOUND + " avec l'id : " + id
                        ));

        // Vérifier que la nouvelle région existe
        verifierRegion(villeDTO.getRegionId());

        villeExistante.setNom(villeDTO.getNom());
        villeExistante.setCodePostal(villeDTO.getCodePostal());
        villeExistante.setLatitude(villeDTO.getLatitude());
        villeExistante.setLongitude(villeDTO.getLongitude());
        villeExistante.setFuseauHoraire(villeDTO.getFuseauHoraire());
        villeExistante.setPopulation(villeDTO.getPopulation());
        villeExistante.setRegionId(villeDTO.getRegionId());

        Ville updatedVille = villeRepository.save(villeExistante);

        String message = "MODIFICATION;" + updatedVille.getId() + ";" + updatedVille.getNom();
        villeMessageProducer.envoyerNotification(message);

        return villeMapper.toDTO(updatedVille);
    }

    @Override
    public void supprimerVille(String id) {

        Ville ville = villeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VILLE_NOT_FOUND + " avec l'id : " + id
                        ));

        // Demander à station-service (OpenFeign) si la ville a encore des stations
        if (!stationClient.findByVilleId(id).isEmpty()) {
            throw new ConflictException(
                    "Impossible de supprimer cette ville : "
                            + "elle possède encore des stations."
            );
        }

        villeRepository.delete(ville);

        String message = "SUPPRESSION;" + ville.getId() + ";" + ville.getNom();
        villeMessageProducer.envoyerNotification(message);
    }

    // Appelée par AlerteConsumer
    @Override
    public void mettreAJourNiveauAlerte(String id, NiveauAlerte niveau) {

        Ville ville = villeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VILLE_NOT_FOUND + " avec l'id : " + id
                        ));

        ville.setNiveauAlerte(niveau);
        villeRepository.save(ville);
    }

    // Appelée par StationConsumer
    @Override
    public void mettreAJourNbStationsActives(String id, Integer nombre) {

        Ville ville = villeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                VILLE_NOT_FOUND + " avec l'id : " + id
                        ));

        ville.setNbStationsActives(nombre);
        villeRepository.save(ville);
    }
}
