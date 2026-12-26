package tn.esprit.ville.service.impl;

import tn.esprit.ville.entity.Region;
import tn.esprit.ville.repository.RegionRepository;
import tn.esprit.ville.repository.PaysRepository;
import tn.esprit.ville.repository.VilleRepository;
import tn.esprit.ville.web.dto.RegionDTO;
import tn.esprit.ville.web.mapper.RegionMapper;
import tn.esprit.ville.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegionServiceImplTest {

    @Mock
    private RegionRepository regionRepository;

    @Mock
    private PaysRepository paysRepository;

    @Mock
    private VilleRepository villeRepository;

    @Mock
    private RegionMapper regionMapper;

    @InjectMocks
    private RegionServiceImpl regionService;

    @Test
    void ajouterRegion_Success() {
        RegionDTO dto = new RegionDTO();
        dto.setNom("Tunis");
        dto.setCodeRegion("TN01");
        dto.setPaysId("p1");

        Region region = new Region();
        region.setNom("Tunis");
        region.setCodeRegion("TN01");
        region.setPaysId("p1");

        Region savedRegion = new Region();
        savedRegion.setId("r1");
        savedRegion.setNom("Tunis");
        savedRegion.setCodeRegion("TN01");
        savedRegion.setPaysId("p1");

        RegionDTO expected = new RegionDTO();
        expected.setId("r1");
        expected.setNom("Tunis");
        expected.setCodeRegion("TN01");
        expected.setPaysId("p1");

        when(paysRepository.findById("p1")).thenReturn(Optional.of(new tn.esprit.ville.entity.Pays()));
        when(regionMapper.toEntity(dto)).thenReturn(region);
        when(regionRepository.save(region)).thenReturn(savedRegion);
        when(regionMapper.toDTO(savedRegion)).thenReturn(expected);

        RegionDTO result = regionService.ajouterRegion(dto);

        assertNotNull(result);
        assertEquals("r1", result.getId());
        assertEquals("Tunis", result.getNom());

        verify(regionRepository).save(region);
    }

    @Test
    void ajouterRegion_PaysNotFound() {
        RegionDTO dto = new RegionDTO();
        dto.setNom("Tunis");
        dto.setCodeRegion("TN01");
        dto.setPaysId("p1");

        when(paysRepository.findById("p1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> regionService.ajouterRegion(dto));

        verify(regionRepository, never()).save(any());
    }

    @Test
    void ajouterRegion_IdAlreadyProvided() {
        RegionDTO dto = new RegionDTO();
        dto.setId("r1");
        dto.setNom("Tunis");
        dto.setCodeRegion("TN01");
        dto.setPaysId("p1");

        assertThrows(IllegalArgumentException.class,
                () -> regionService.ajouterRegion(dto));

        verify(regionRepository, never()).save(any());
    }

    @Test
    void getRegionById_NotFound() {
        when(regionRepository.findById("r1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> regionService.getRegionById("r1"));
    }

    @Test
    void supprimerRegion_HasCities() {
        Region region = new Region();
        region.setId("r1");

        when(regionRepository.findById("r1")).thenReturn(Optional.of(region));
        when(villeRepository.existsByRegionId("r1")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> regionService.supprimerRegion("r1"));

        verify(regionRepository, never()).delete(any());
    }

    @Test
    void supprimerRegion_Success() {
        Region region = new Region();
        region.setId("r1");

        when(regionRepository.findById("r1")).thenReturn(Optional.of(region));
        when(villeRepository.existsByRegionId("r1")).thenReturn(false);

        regionService.supprimerRegion("r1");

        verify(regionRepository).delete(region);
    }
}