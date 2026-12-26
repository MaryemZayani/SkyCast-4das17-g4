
package tn.esprit.ville.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.ville.entity.Pays;
import tn.esprit.ville.web.dto.PaysDTO;
import tn.esprit.ville.web.mapper.PaysMapper;
import tn.esprit.ville.repository.PaysRepository;
import tn.esprit.ville.repository.RegionRepository;
import tn.esprit.ville.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaysServiceImplTest {

    @Mock
    private PaysRepository paysRepository;

    @Mock
    private RegionRepository regionRepository;

    @Mock
    private PaysMapper paysMapper;

    @InjectMocks
    private PaysServiceImpl paysService;


    // TEST 1 : Ajouter un pays avec succès
    @Test
    void ajouterPays_Success() {

        PaysDTO dto = new PaysDTO(null, "Tunisie", "TN");

        Pays pays = new Pays();
        pays.setNom("Tunisie");
        pays.setCodeISO("TN");

        Pays savedPays = new Pays();
        savedPays.setId("123");
        savedPays.setNom("Tunisie");
        savedPays.setCodeISO("TN");

        PaysDTO expected = new PaysDTO("123", "Tunisie", "TN");

        when(paysRepository.findByCodeISO("TN"))
                .thenReturn(Optional.empty());

        when(paysMapper.toEntity(dto)).thenReturn(pays);

        when(paysRepository.save(pays)).thenReturn(savedPays);

        when(paysMapper.toDTO(savedPays)).thenReturn(expected);

        PaysDTO result = paysService.ajouterPays(dto);

        assertNotNull(result);
        assertEquals("123", result.getId());
        assertEquals("Tunisie", result.getNom());
        assertEquals("TN", result.getCodeISO());

        verify(paysRepository).save(pays);
    }


    // TEST 2 : Refuser un code ISO déjà utilisé
    @Test
    void ajouterPays_DuplicateCode() {

        PaysDTO dto = new PaysDTO(null, "Tunisie", "TN");

        Pays existing = new Pays();
        existing.setId("123");
        existing.setCodeISO("TN");

        when(paysRepository.findByCodeISO("TN"))
                .thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> paysService.ajouterPays(dto));

        verify(paysRepository, never()).save(any());
    }


    // TEST 3 : Refuser un ID fourni lors de la création
    @Test
    void ajouterPays_IdAlreadyProvided() {

        PaysDTO dto = new PaysDTO("123", "Tunisie", "TN");

        assertThrows(IllegalArgumentException.class,
                () -> paysService.ajouterPays(dto));

        verifyNoInteractions(paysRepository);
    }


    // TEST 4 : Pays inexistant
    @Test
    void getPaysById_NotFound() {

        when(paysRepository.findById("999"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> paysService.getPaysById("999"));
    }


    // TEST 5 : Empêcher la suppression si des régions existent
    @Test
    void supprimerPays_HasRegions() {

        Pays pays = new Pays();
        pays.setId("123");

        when(paysRepository.findById("123"))
                .thenReturn(Optional.of(pays));

        when(regionRepository.existsByPaysId("123"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> paysService.supprimerPays("123"));

        verify(paysRepository, never()).delete(any());
    }


    // TEST 6 : Supprimer un pays sans régions
    @Test
    void supprimerPays_Success() {

        Pays pays = new Pays();
        pays.setId("123");

        when(paysRepository.findById("123"))
                .thenReturn(Optional.of(pays));

        when(regionRepository.existsByPaysId("123"))
                .thenReturn(false);

        paysService.supprimerPays("123");

        verify(paysRepository).delete(pays);
    }
}
