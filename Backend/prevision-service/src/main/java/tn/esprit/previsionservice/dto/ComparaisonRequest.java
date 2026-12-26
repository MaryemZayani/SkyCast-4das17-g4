package tn.esprit.previsionservice.dto;

import jakarta.validation.constraints.NotNull;

public record ComparaisonRequest(@NotNull Long previsionId, @NotNull Long stationId) {
}