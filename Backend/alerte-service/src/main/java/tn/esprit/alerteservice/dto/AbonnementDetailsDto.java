package tn.esprit.alerteservice.dto;

import tn.esprit.alerteservice.client.dto.VilleDto;
import tn.esprit.alerteservice.model.AbonnementAlerte;

public record AbonnementDetailsDto(
        AbonnementAlerte abonnement,
        VilleDto ville) {
}