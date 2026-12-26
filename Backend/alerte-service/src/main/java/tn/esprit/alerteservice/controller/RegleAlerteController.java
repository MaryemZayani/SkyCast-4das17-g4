package tn.esprit.alerteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.alerteservice.model.RegleAlerte;
import tn.esprit.alerteservice.service.RegleAlerteService;

import java.util.List;

@RestController
@RequestMapping("/api/regles-alerte")
@RequiredArgsConstructor
public class RegleAlerteController {

    private final RegleAlerteService service;

    // GET /api/regles-alerte -> 200
    @GetMapping
    public List<RegleAlerte> getAll() {
        return service.findAll();
    }

    // GET /api/regles-alerte/{id} -> 200 / 404
    @GetMapping("/{id}")
    public RegleAlerte getById(@PathVariable String id) {
        return service.findById(id);
    }

    // POST /api/regles-alerte -> 201 / 400
    @PostMapping
    public ResponseEntity<RegleAlerte> create(@Valid @RequestBody RegleAlerte regle) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(regle));
    }

    // PUT /api/regles-alerte/{id} -> 200 / 400 / 404
    @PutMapping("/{id}")
    public RegleAlerte update(@PathVariable String id, @Valid @RequestBody RegleAlerte regle) {
        return service.update(id, regle);
    }

    // DELETE /api/regles-alerte/{id} -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
