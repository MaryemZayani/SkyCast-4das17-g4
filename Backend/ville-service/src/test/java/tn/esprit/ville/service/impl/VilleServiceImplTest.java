package tn.esprit.ville.service.impl;

import tn.esprit.ville.entity.NiveauAlerte;
import tn.esprit.ville.entity.Region;
import tn.esprit.ville.entity.Ville;
import tn.esprit.ville.producer.VilleMessageProducer;
import tn.esprit.ville.repository.VilleRepository;
import tn.esprit.ville.repository.RegionRepository;
import tn.esprit.ville.web.dto.StationResponse;
import tn.esprit.ville.web.dto.VilleDTO;
import tn.esprit.ville.web.mapper.VilleMapper;
import tn.esprit.ville.exception.ConflictException;
import tn.esprit.ville.exception.ResourceNotFoundException;
import tn.esprit.ville.feignClient.StationClient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VilleServiceImplTest {

    @Mock
    private VilleRepository villeRepository;

    @Mock
    private RegionRepository regionRepository;

    @Mock
    private VilleMapper villeMapper;

    @Mock
    private VilleMessageProducer villeMessageProducer;

    @Mock
    private StationClient stationClient;

    @InjectMocks
    private VilleServiceImpl villeService;

    @Test
    void ajouterVille_Success() {
        VilleDTO dto = new VilleDTO();
        dto.setNom("Tunis");
        dto.setCodePostal("1000");
        dto.setLatitude(36.8065);
        dto.setLongitude(10.1815);
        dto.setFuseauHoraire("Africa/Tunis");
        dto.setPopulation(1000000);
        dto.setRegionId("r1");

        Ville ville = new Ville();
        ville.setNom("Tunis");
        ville.setRegionId("r1");

        Ville savedVille = new Ville();
        savedVille.setId("v1");
        savedVille.setNom("Tunis");
        savedVille.setRegionId("r1");

        VilleDTO expected = new VilleDTO();
        expected.setId("v1");
        expected.setNom("Tunis");
        expected.setRegionId("r1");

        when(regionRepository.findById("r1")).thenReturn(Optional.of(new tn.esprit.ville.entity.Region()));
        when(villeMapper.toEntity(dto)).thenReturn(ville);
        when(villeRepository.save(ville)).thenReturn(savedVille);
        when(villeMapper.toDTO(savedVille)).thenReturn(expected);

        VilleDTO result = villeService.ajouterVille(dto);

        assertNotNull(result);
        assertEquals("v1", result.getId());
        assertEquals("Tunis", result.getNom());

        verify(villeRepository).save(ville);
        verify(villeMessageProducer).envoyerNotification("AJOUT;v1;Tunis");
    }

    @Test
    void ajouterVille_RegionNotFound() {
        VilleDTO dto = new VilleDTO();
        dto.setNom("Tunis");
        dto.setCodePostal("1000");
        dto.setLatitude(36.8065);
        dto.setLongitude(10.1815);
        dto.setFuseauHoraire("Africa/Tunis");
        dto.setPopulation(1000000);
        dto.setRegionId("r1");

        when(regionRepository.findById("r1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> villeService.ajouterVille(dto));

        verify(villeRepository, never()).save(any());
    }

    @Test
    void ajouterVille_IdAlreadyProvided() {
        VilleDTO dto = new VilleDTO();
        dto.setId("v1");
        dto.setNom("Tunis");
        dto.setRegionId("r1");

        assertThrows(IllegalArgumentException.class,
                () -> villeService.ajouterVille(dto));

        verify(villeRepository, never()).save(any());
    }

    @Test
    void getVilleById_NotFound() {
        when(villeRepository.findById("v1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> villeService.getVilleById("v1"));
    }

    @Test
    void supprimerVille_Success() {
        Ville ville = new Ville();
        ville.setId("v1");
        ville.setNom("Tunis");

        when(villeRepository.findById("v1")).thenReturn(Optional.of(ville));
        when(stationClient.findByVilleId("v1")).thenReturn(List.of());

        villeService.supprimerVille("v1");

        verify(villeRepository).delete(ville);
        verify(villeMessageProducer).envoyerNotification("SUPPRESSION;v1;Tunis");
    }

    @Test
    void supprimerVille_AvecStations() {
        Ville ville = new Ville();
        ville.setId("v1");
        ville.setNom("Tunis");

        when(villeRepository.findById("v1")).thenReturn(Optional.of(ville));
        when(stationClient.findByVilleId("v1"))
                .thenReturn(List.of(new StationResponse(1L, "Station Tunis", "v1")));

        assertThrows(ConflictException.class,
                () -> villeService.supprimerVille("v1"));

        // La ville reste en base et aucun message n'est envoyé
        verify(villeRepository, never()).delete(any());
        verify(villeMessageProducer, never()).envoyerNotification(any());
    }

    @Test
    void modifierVille_Success() {
        Ville ville = new Ville();
        ville.setId("v1");
        ville.setNom("Tunis");
        ville.setNiveauAlerte(NiveauAlerte.ROUGE);

        VilleDTO dto = new VilleDTO();
        dto.setNom("Tunis Centre");
        dto.setRegionId("r1");

        when(villeRepository.findById("v1")).thenReturn(Optional.of(ville));
        when(regionRepository.findById("r1")).thenReturn(Optional.of(new Region()));
        when(villeRepository.save(ville)).thenReturn(ville);

        villeService.modifierVille("v1", dto);

        assertEquals("Tunis Centre", ville.getNom());
        // La modification ne doit pas changer la couleur
        assertEquals(NiveauAlerte.ROUGE, ville.getNiveauAlerte());
        verify(villeMessageProducer).envoyerNotification("MODIFICATION;v1;Tunis Centre");
    }

    @Test
    void mettreAJourNiveauAlerte_Success() {
        Ville ville = new Ville();
        ville.setId("v1");

        when(villeRepository.findById("v1")).thenReturn(Optional.of(ville));

        villeService.mettreAJourNiveauAlerte("v1", NiveauAlerte.ROUGE);

        assertEquals(NiveauAlerte.ROUGE, ville.getNiveauAlerte());
        verify(villeRepository).save(ville);
        verify(villeMessageProducer, never()).envoyerNotification(any());
    }

    @Test
    void mettreAJourNbStationsActives_Success() {
        Ville ville = new Ville();
        ville.setId("v1");

        when(villeRepository.findById("v1")).thenReturn(Optional.of(ville));

        villeService.mettreAJourNbStationsActives("v1", 3);

        assertEquals(3, ville.getNbStationsActives());
        verify(villeRepository).save(ville);
    }

    @Test
    void supprimerVille_NotFound() {
        when(villeRepository.findById("v1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> villeService.supprimerVille("v1"));

        verify(villeRepository, never()).delete(any());
    }
}