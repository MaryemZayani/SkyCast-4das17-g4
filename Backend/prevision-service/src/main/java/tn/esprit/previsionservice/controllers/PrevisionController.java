package tn.esprit.previsionservice.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.previsionservice.dto.PrevisionDTO;
import tn.esprit.previsionservice.entities.Prevision;
import tn.esprit.previsionservice.services.PrevisionService;

import java.util.List;

@RestController
@RequestMapping("/api/previsions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Prévisions", description = "Gestion des prévisions météo")
public class PrevisionController {

    private final PrevisionService previsionService;

    @Value("${server.port}")
    private String port;

    @Operation(summary = "Afficher le port de l'instance (test du load balancer)")
    @GetMapping("/port")
    public String port() {
        return "Instance sur le port " + port;
    }

    @Operation(summary = "Ajouter une prévision")
    @ApiResponse(responseCode = "201", description = "Prévision créée")
    @ApiResponse(responseCode = "404", description = "Ville introuvable")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prevision ajouter(@Valid @RequestBody PrevisionDTO dto) {
        return previsionService.ajouter(convertir(dto));
    }

    @Operation(summary = "Lister toutes les prévisions")
    @GetMapping
    public List<Prevision> consulterTout() {
        return previsionService.consulterTout();
    }

    @Operation(summary = "Prévisions d'une ville sur 7 jours (public)")
    @GetMapping("/ville/{villeId}/7jours")
    public List<Prevision> consulterSeptJours(@PathVariable String villeId) {
        return previsionService.consulterSeptJours(villeId);
    }

    @Operation(summary = "Consulter une prévision par son id")
    @ApiResponse(responseCode = "200", description = "Prévision trouvée")
    @ApiResponse(responseCode = "404", description = "Prévision introuvable")
    @GetMapping("/{id}")
    public Prevision consulter(@PathVariable Long id) {
        return previsionService.consulter(id);
    }

    @Operation(summary = "Modifier une prévision")
    @PutMapping("/{id}")
    public Prevision modifier(@PathVariable Long id,
                              @Valid @RequestBody PrevisionDTO dto) {
        return previsionService.modifier(id, convertir(dto));
    }

    @Operation(summary = "Supprimer une prévision")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        previsionService.supprimer(id);
    }

    private Prevision convertir(PrevisionDTO dto) {
        Prevision prevision = new Prevision();

        prevision.setDatePrevision(dto.getDatePrevision());
        prevision.setTemperatureMin(dto.getTemperatureMin());
        prevision.setTemperatureMax(dto.getTemperatureMax());
        prevision.setCondition(dto.getCondition());
        prevision.setProbabilitePluie(dto.getProbabilitePluie());
        prevision.setVitesseVent(dto.getVitesseVent());
        prevision.setVilleId(dto.getVilleId());

        return prevision;
    }
}