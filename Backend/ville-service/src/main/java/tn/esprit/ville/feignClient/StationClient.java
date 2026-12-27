package tn.esprit.ville.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.ville.web.dto.StationResponse;

import java.util.List;

// name = nom de station-service dans Eureka (pas d'URL ni de port)
@FeignClient(name = "station-service", configuration = TokenFeignConfig.class)
public interface StationClient {

    // Même chemin que dans le contrôleur de station-service
    @GetMapping("/api/stations")
    List<StationResponse> findByVilleId(@RequestParam("villeId") String villeId);
}
