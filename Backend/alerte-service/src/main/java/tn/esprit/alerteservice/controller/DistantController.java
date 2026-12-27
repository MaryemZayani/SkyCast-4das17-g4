package tn.esprit.alerteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.alerteservice.client.VilleClient;
import tn.esprit.alerteservice.client.dto.VilleDto;

@RestController
@RequestMapping("/api/distant")
@RequiredArgsConstructor
public class DistantController {

    private final VilleClient villeClient;

    @GetMapping("/villes/{id}")
    public VilleDto ville(@PathVariable String id) {
        return villeClient.getVille(id);
    }
}