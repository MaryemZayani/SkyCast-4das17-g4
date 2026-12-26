package tn.esprit.previsionservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.previsionservice.dto.VilleResponse;

@FeignClient(name = "ville-service")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleResponse getVilleById(@PathVariable("id") String id);
}