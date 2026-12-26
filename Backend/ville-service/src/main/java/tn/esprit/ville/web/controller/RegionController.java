package tn.esprit.ville.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import tn.esprit.ville.web.dto.RegionDTO;
import tn.esprit.ville.service.RegionService;

import java.util.List;

// Lecture ouverte à tous (voir SecurityConfig). Les méthodes marquées hasRole('admin') sont réservées à admin.
@RestController
@RequestMapping("/api/regions")
@RequiredArgsConstructor
@Tag(name = "Régions", description = "Gestion des régions")
public class RegionController {

    private final RegionService regionService;

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Créer une région")
    @ApiResponse(responseCode = "201", description = "Région créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Pays introuvable")
    public ResponseEntity<RegionDTO> ajouterRegion(
            @Valid @RequestBody RegionDTO regionDTO) {

        RegionDTO saved = regionService.ajouterRegion(regionDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    @Operation(summary = "Lister toutes les régions")
    @ApiResponse(responseCode = "200", description = "Liste des régions récupérée")
    public ResponseEntity<List<RegionDTO>> getAllRegions() {

        return ResponseEntity.ok(regionService.getAllRegions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une région par son ID")
    @ApiResponse(responseCode = "200", description = "Région trouvée")
    @ApiResponse(responseCode = "404", description = "Région introuvable")
    public ResponseEntity<RegionDTO> getRegionById(
            @Parameter(description = "Identifiant de la région")
            @PathVariable String id) {

        return ResponseEntity.ok(regionService.getRegionById(id));
    }

    @GetMapping("/pays/{paysId}")
    @Operation(summary = "Lister les régions d'un pays")
    @ApiResponse(responseCode = "200", description = "Régions du pays récupérées")
    @ApiResponse(responseCode = "404", description = "Pays introuvable")
    public ResponseEntity<List<RegionDTO>> getRegionsByPays(
            @Parameter(description = "Identifiant du pays")
            @PathVariable String paysId) {

        return ResponseEntity.ok(
                regionService.getRegionsByPays(paysId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Modifier une région")
    @ApiResponse(responseCode = "200", description = "Région modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Région ou pays introuvable")
    public ResponseEntity<RegionDTO> modifierRegion(
            @Parameter(description = "Identifiant de la région à modifier")
            @PathVariable String id,
            @Valid @RequestBody RegionDTO regionDTO) {

        return ResponseEntity.ok(
                regionService.modifierRegion(id, regionDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Supprimer une région")
    @ApiResponse(responseCode = "204", description = "Région supprimée")
    @ApiResponse(responseCode = "400", description = "La région possède encore des villes")
    @ApiResponse(responseCode = "404", description = "Région introuvable")
    public ResponseEntity<Void> supprimerRegion(
            @Parameter(description = "Identifiant de la région à supprimer")
            @PathVariable String id) {

        regionService.supprimerRegion(id);

        return ResponseEntity.noContent().build();
    }
}