package tn.esprit.alerteservice.event;

import tn.esprit.alerteservice.model.NiveauAlerte;
import tn.esprit.alerteservice.model.TypeAlerte;

public record AlerteCreatedEvent(
        String alerteId,
        TypeAlerte type,
        NiveauAlerte niveau,
        String villeId,
        String message) {
}