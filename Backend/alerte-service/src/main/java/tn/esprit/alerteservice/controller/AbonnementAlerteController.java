package tn.esprit.alerteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.alerteservice.dto.AbonnementDetailsDto;
import tn.esprit.alerteservice.model.AbonnementAlerte;
import tn.esprit.alerteservice.service.AbonnementAlerteService;

import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@RequiredArgsConstructor
public class AbonnementAlerteController {

    private final AbonnementAlerteService service;

    // GET /api/abonnements?utilisateurId=1&villeId=674a... (filtres facultatifs)
    @GetMapping
    public List<AbonnementAlerte> getAll(@RequestParam(required = false) Long utilisateurId,
                                         @RequestParam(required = false) String villeId) {
        return service.findAll(utilisateurId, villeId);
    }

    // GET /api/abonnements/{id} -> abonnement enrichi (2 appels Feign)
    @GetMapping("/{id}")
    public AbonnementDetailsDto getById(@PathVariable String id) {
        return service.findDetails(id);
    }

    // POST /api/abonnements -> 201 / 400 / 404 / 409 / 502 / 503
    @PostMapping
    public ResponseEntity<AbonnementAlerte> create(@Valid @RequestBody AbonnementAlerte abonnement) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(abonnement));
    }

    // PUT /api/abonnements/{id} : modifie "actif"
    @PutMapping("/{id}")
    public AbonnementAlerte update(@PathVariable String id, @RequestBody AbonnementAlerte data) {
        return service.update(id, data.getActif());
    }

    // DELETE /api/abonnements/{id} -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}