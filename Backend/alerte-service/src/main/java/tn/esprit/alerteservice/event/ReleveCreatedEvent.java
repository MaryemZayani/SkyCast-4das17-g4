package tn.esprit.alerteservice.event;

import java.util.Map;

public record ReleveCreatedEvent(
        Long releveId,
        String villeId,
        Long stationId,
        Map<String, Double> mesures) {
}