package tn.esprit.alerteservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.alerteservice.client.dto.UtilisateurDto;

@FeignClient(name = "auth-service")
public interface AuthClient {

    // ADAPTER : chemin exact du contrôleur d'auth-service
    @GetMapping("/api/users/{id}")
    UtilisateurDto getUtilisateur(@PathVariable("id") Long id);
}