package tn.esprit.previsionservice.controllers;

import tn.esprit.previsionservice.dto.ComparaisonPrevisionDTO;
import tn.esprit.previsionservice.entities.ComparaisonPrevision;
import tn.esprit.previsionservice.entities.Prevision;
import tn.esprit.previsionservice.services.ComparaisonPrevisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import jakarta.validation.Valid;
import tn.esprit.previsionservice.dto.ComparaisonRequest;

@RestController
@RequestMapping("/api/comparaisons")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ComparaisonPrevisionController {

    private final ComparaisonPrevisionService comparaisonService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComparaisonPrevision ajouter(@Valid @RequestBody ComparaisonRequest request) {
        return comparaisonService.comparer(request.previsionId(), request.stationId());
    }

    @GetMapping
    public List<ComparaisonPrevision> consulterTout() {
        return comparaisonService.consulterTout();
    }

    @GetMapping("/{id}")
    public ComparaisonPrevision consulter(@PathVariable Long id) {
        return comparaisonService.consulter(id);
    }

    @PutMapping("/{id}")
    public ComparaisonPrevision modifier(
            @PathVariable Long id,
            @RequestBody ComparaisonPrevisionDTO dto) {
        return comparaisonService.modifier(id, convertir(dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        comparaisonService.supprimer(id);
    }

    private ComparaisonPrevision convertir(
            ComparaisonPrevisionDTO dto) {

        ComparaisonPrevision comparaison =
                new ComparaisonPrevision();

        Prevision prevision = new Prevision();
        prevision.setId(dto.getPrevisionId());

        comparaison.setPrevision(prevision);
        comparaison.setTemperatureMesure(dto.getTemperatureMesure());
        comparaison.setDateComparaison(dto.getDateComparaison());

        return comparaison;
    }
}