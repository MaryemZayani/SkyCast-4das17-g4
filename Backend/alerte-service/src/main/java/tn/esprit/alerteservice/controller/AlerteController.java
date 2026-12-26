package tn.esprit.alerteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.alerteservice.model.Alerte;
import tn.esprit.alerteservice.service.AlerteService;

import java.util.List;

@RestController
@RequestMapping("/api/alertes")
@RequiredArgsConstructor
public class AlerteController {

    private final AlerteService service;

    // GET /api/alertes/actives -> 200 (public)
    @GetMapping("/actives")
    public List<Alerte> getActives() {
        return service.findActives();
    }

    // POST /api/alertes -> 201 / 400 (ADMIN)
    @PostMapping
    public ResponseEntity<Alerte> create(@Valid @RequestBody Alerte alerte) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(alerte));
    }

    // ----- Endpoints supplementaires (hors contrat de la slide 28) -----

    @GetMapping
    public List<Alerte> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Alerte getById(@PathVariable String id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public Alerte update(@PathVariable String id, @Valid @RequestBody Alerte alerte) {
        return service.update(id, alerte);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @org.springframework.beans.factory.annotation.Value("${server.port}")
    private String port;

    @GetMapping("/port")
    public String port() {
        return "Instance port " + port;
    }
}
