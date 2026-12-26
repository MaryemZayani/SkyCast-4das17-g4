package tn.esprit.alerteservice.event;

import java.util.Map;

public record PrevisionEvent(
        Long previsionId,
        String villeId,
        Map<String, Double> mesures) {
}