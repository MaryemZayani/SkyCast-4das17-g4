package tn.esprit.releveservice.controllers;

import tn.esprit.releveservice.entities.ResumeJournalier;
import tn.esprit.releveservice.services.IResumeJournalierService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/resumes-journaliers")
public class ResumeJournalierController {

    private final IResumeJournalierService resumeJournalierService;
    @PostMapping("/calculer")
    public ResumeJournalier calculer(
            @RequestParam Long stationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour) {
        return resumeJournalierService.calculer(stationId, jour);
    }
    public ResumeJournalierController(IResumeJournalierService resumeJournalierService) {
        this.resumeJournalierService = resumeJournalierService;
    }

    @PostMapping
    public ResponseEntity<ResumeJournalier> ajouter(@RequestBody ResumeJournalier resumeJournalier) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resumeJournalierService.ajouter(resumeJournalier));
    }

    @GetMapping
    public List<ResumeJournalier> consulterTous() {
        return resumeJournalierService.consulterTous();
    }

    @GetMapping("/{id}")
    public ResumeJournalier consulter(@PathVariable Long id) {
        return resumeJournalierService.consulter(id);
    }

    @PutMapping("/{id}")
    public ResumeJournalier modifier(@PathVariable Long id,
                                     @RequestBody ResumeJournalier resumeJournalier) {
        return resumeJournalierService.modifier(id, resumeJournalier);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        resumeJournalierService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
