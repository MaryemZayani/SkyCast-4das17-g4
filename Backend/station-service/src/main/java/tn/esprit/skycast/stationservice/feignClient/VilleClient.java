package tn.esprit.skycast.stationservice.feignClient;

import tn.esprit.skycast.stationservice.web.dto.VilleDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ville-service")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleDto findById(@PathVariable("id") String id);
}