package tn.esprit.previsionservice.dto;

import java.time.LocalDateTime;

public record ReleveResponse(Long id, LocalDateTime dateReleve, Double temperature) {
}