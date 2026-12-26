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

import tn.esprit.ville.web.dto.PaysDTO;
import tn.esprit.ville.service.PaysService;

import java.util.List;

// Lecture ouverte à tous (voir SecurityConfig). Les méthodes marquées hasRole('admin') sont réservées à admin.
@RestController
@RequestMapping("/api/pays")
@RequiredArgsConstructor
@Tag(name = "Pays", description = "Gestion des pays")
public class PaysController {

    private final PaysService paysService;

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Créer un pays")
    @ApiResponse(responseCode = "201", description = "Pays créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou code ISO déjà existant")
    public ResponseEntity<PaysDTO> ajouterPays(@Valid @RequestBody PaysDTO paysDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paysService.ajouterPays(paysDTO));
    }

    @GetMapping
    @Operation(summary = "Lister tous les pays")
    @ApiResponse(responseCode = "200", description = "Liste des pays récupérée")
    public ResponseEntity<List<PaysDTO>> getAllPays() {
        return ResponseEntity.ok(paysService.getAllPays());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un pays par son ID")
    @ApiResponse(responseCode = "200", description = "Pays trouvé")
    @ApiResponse(responseCode = "404", description = "Pays introuvable")
    public ResponseEntity<PaysDTO> getPaysById(
            @Parameter(description = "Identifiant du pays") @PathVariable String id) {
        return ResponseEntity.ok(paysService.getPaysById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Modifier un pays")
    @ApiResponse(responseCode = "200", description = "Pays modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides ou code ISO déjà utilisé")
    @ApiResponse(responseCode = "404", description = "Pays introuvable")
    public ResponseEntity<PaysDTO> modifierPays(
            @Parameter(description = "Identifiant du pays à modifier") @PathVariable String id,
            @Valid @RequestBody PaysDTO paysDTO) {
        return ResponseEntity.ok(paysService.modifierPays(id, paysDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "Supprimer un pays")
    @ApiResponse(responseCode = "204", description = "Pays supprimé")
    @ApiResponse(responseCode = "400", description = "Le pays possède encore des régions")
    @ApiResponse(responseCode = "404", description = "Pays introuvable")
    public ResponseEntity<Void> supprimerPays(
            @Parameter(description = "Identifiant du pays à supprimer") @PathVariable String id) {
        paysService.supprimerPays(id);
        return ResponseEntity.noContent().build();
    }
}