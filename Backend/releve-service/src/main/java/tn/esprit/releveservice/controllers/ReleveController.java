package tn.esprit.releveservice.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import tn.esprit.releveservice.entities.Releve;
import tn.esprit.releveservice.services.IReleveService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/releves")
public class ReleveController {

    private final IReleveService releveService;
    @Value("${server.port}")
    private String port;
    public ReleveController(IReleveService releveService) {
        this.releveService = releveService;
    }
    @GetMapping("/instance")
    public String instance() {
        System.out.println("Requête traitée par l'instance " + port);
        return "Relevé - instance " + port;
    }

    @PostMapping
    public ResponseEntity<Releve> ajouter(@Valid @RequestBody Releve releve) {
        return ResponseEntity.status(HttpStatus.CREATED).body(releveService.ajouter(releve));
    }

    @GetMapping
    public List<Releve> consulterTous() {
        return releveService.consulterTous();
    }

    @GetMapping("/{id}")
    public Releve consulter(@PathVariable Long id) {
        return releveService.consulter(id);
    }

    @PutMapping("/{id}")
    public Releve modifier(@PathVariable Long id, @Valid @RequestBody Releve releve) {
        return releveService.modifier(id, releve);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        releveService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/station/{stationId}")
    public List<Releve> consulterParStationId(@PathVariable Long stationId) {
        return releveService.consulterParStationId(stationId);
    }
}
