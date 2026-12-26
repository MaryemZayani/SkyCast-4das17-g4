package tn.esprit.previsionservice.event;

import java.util.Map;

public record PrevisionEvent(
        Long previsionId,
        String villeId,
        Map<String, Double> mesures
) {
}