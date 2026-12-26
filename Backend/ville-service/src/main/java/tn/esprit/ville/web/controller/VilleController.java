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

import tn.esprit.ville.web.dto.VilleDTO;
import tn.esprit.ville.service.VilleService;

import java.util.List;

// Lecture ouverte à tous (voir SecurityConfig). Les méthodes marquées hasRole('admin') sont réservées à admin.
@RestController
@RequestMapping("/api/villes")
@RequiredArgsConstructor
@Tag(name = "Villes", description = "Gestion des villes")
public class VilleController {

    private final VilleService villeService;

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Créer une ville")
    @ApiResponse(responseCode = "201", description = "Ville créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Région introuvable")
    public ResponseEntity<VilleDTO> ajouterVille(
            @Valid @RequestBody VilleDTO villeDTO) {

        VilleDTO saved = villeService.ajouterVille(villeDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    @Operation(summary = "Lister toutes les villes")
    @ApiResponse(responseCode = "200", description = "Liste des villes récupérée")
    public ResponseEntity<List<VilleDTO>> getAllVilles() {

        return ResponseEntity.ok(villeService.getAllVilles());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une ville par son ID")
    @ApiResponse(responseCode = "200", description = "Ville trouvée")
    @ApiResponse(responseCode = "404", description = "Ville introuvable")
    public ResponseEntity<VilleDTO> getVilleById(
            @Parameter(description = "Identifiant de la ville")
            @PathVariable String id) {

        return ResponseEntity.ok(villeService.getVilleById(id));
    }

    @GetMapping("/region/{regionId}")
    @Operation(summary = "Lister les villes d'une région")
    @ApiResponse(responseCode = "200", description = "Villes de la région récupérées")
    @ApiResponse(responseCode = "404", description = "Région introuvable")
    public ResponseEntity<List<VilleDTO>> getVillesByRegion(
            @Parameter(description = "Identifiant de la région")
            @PathVariable String regionId) {

        return ResponseEntity.ok(
                villeService.getVillesByRegion(regionId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Modifier une ville")
    @ApiResponse(responseCode = "200", description = "Ville modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Ville ou région introuvable")
    public ResponseEntity<VilleDTO> modifierVille(
            @Parameter(description = "Identifiant de la ville à modifier")
            @PathVariable String id,
            @Valid @RequestBody VilleDTO villeDTO) {

        return ResponseEntity.ok(
                villeService.modifierVille(id, villeDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Supprimer une ville")
    @ApiResponse(responseCode = "204", description = "Ville supprimée")
    @ApiResponse(responseCode = "404", description = "Ville introuvable")
    @ApiResponse(responseCode = "409", description = "La ville possède encore des stations")
    @ApiResponse(responseCode = "502", description = "Réponse illisible de station-service")
    @ApiResponse(responseCode = "503", description = "station-service indisponible")
    public ResponseEntity<Void> supprimerVille(
            @Parameter(description = "Identifiant de la ville à supprimer")
            @PathVariable String id) {

        villeService.supprimerVille(id);

        return ResponseEntity.noContent().build();
    }
}