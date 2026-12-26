package tn.esprit.skycast.stationservice.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import tn.esprit.skycast.stationservice.domain.Capteur;
import tn.esprit.skycast.stationservice.service.ICapteurService;
import tn.esprit.skycast.stationservice.service.IStationService;
import tn.esprit.skycast.stationservice.web.dto.CapteurDTO;
import tn.esprit.skycast.stationservice.web.mapper.ICapteurMapper;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/capteurs")
@RequiredArgsConstructor
@Tag(name = "Capteurs", description = "Gestion des capteurs meteorologiques")
public class CapteurController {

    private final ICapteurService capteurService;
    private final IStationService stationService;
    private final ICapteurMapper capteurMapper;

    @Operation(summary = "Ajouter un capteur")
    @ApiResponse(responseCode = "201", description = "Capteur cree")
    @PreAuthorize("hasRole('admin')")
    @PostMapping
    public ResponseEntity<CapteurDTO> addCapteur(
            @Valid @RequestBody CapteurDTO capteurDTO) {

        Capteur capteur = capteurMapper.toEntity(capteurDTO);

        capteur.setStation(
                stationService.getStationById(capteurDTO.getStationId()));

        CapteurDTO result = capteurMapper.toDTO(
                capteurService.addCapteur(capteur));

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "Afficher tous les capteurs")
    @ApiResponse(responseCode = "200", description = "Liste des capteurs")
    @PreAuthorize("hasRole('admin')")
    @GetMapping
    public List<CapteurDTO> getAllCapteurs() {

        return capteurService.getAllCapteurs()
                .stream()
                .map(capteurMapper::toDTO)
                .toList();
    }

    @Operation(summary = "Rechercher un capteur par ID")
    @ApiResponse(responseCode = "200", description = "Capteur trouve")
    @PreAuthorize("hasRole('admin')")
    @GetMapping("/{id}")
    public CapteurDTO getCapteurById(@PathVariable Long id) {

        return capteurMapper.toDTO(
                capteurService.getCapteurById(id));
    }

    @Operation(summary = "Modifier un capteur")
    @ApiResponse(responseCode = "200", description = "Capteur modifie")
    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    public CapteurDTO updateCapteur(
            @PathVariable Long id,
            @Valid @RequestBody CapteurDTO capteurDTO) {

        return capteurMapper.toDTO(
                capteurService.updateCapteur(
                        id, capteurMapper.toEntity(capteurDTO)));
    }

    @Operation(summary = "Supprimer un capteur")
    @ApiResponse(responseCode = "204", description = "Capteur supprime")
    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCapteur(@PathVariable Long id) {

        capteurService.deleteCapteur(id);

        return ResponseEntity.noContent().build();
    }
}