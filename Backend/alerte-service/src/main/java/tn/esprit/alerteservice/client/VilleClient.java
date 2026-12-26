package tn.esprit.alerteservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.alerteservice.client.dto.VilleDto;

// name = nom du service dans Eureka (aucune URL ni port en dur)
@FeignClient(name = "ville-service")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleDto getVille(@PathVariable("id") String id);
}