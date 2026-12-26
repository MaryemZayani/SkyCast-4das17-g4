package tn.esprit.alerteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.alerteservice.client.AuthClient;
import tn.esprit.alerteservice.client.VilleClient;
import tn.esprit.alerteservice.client.dto.UtilisateurDto;
import tn.esprit.alerteservice.client.dto.VilleDto;

@RestController
@RequestMapping("/api/distant")
@RequiredArgsConstructor
public class DistantController {

    private final VilleClient villeClient;
    private final AuthClient authClient;

    @GetMapping("/villes/{id}")
    public VilleDto ville(@PathVariable String id) {
        return villeClient.getVille(id);
    }

    @GetMapping("/utilisateurs/{id}")
    public UtilisateurDto utilisateur(@PathVariable Long id) {
        return authClient.getUtilisateur(id);
    }
}