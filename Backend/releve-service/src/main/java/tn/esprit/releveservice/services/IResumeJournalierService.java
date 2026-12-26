package tn.esprit.releveservice.services;

import tn.esprit.releveservice.entities.ResumeJournalier;
import java.time.LocalDate;
import java.util.List;

public interface IResumeJournalierService {

    ResumeJournalier ajouter(ResumeJournalier resumeJournalier);

    ResumeJournalier modifier(Long id, ResumeJournalier resumeJournalier);
    ResumeJournalier calculer(Long stationId, LocalDate jour);
    void supprimer(Long id);

    ResumeJournalier consulter(Long id);

    List<ResumeJournalier> consulterTous();
}
