package tn.esprit.releveservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "station-service", configuration = TokenFeignConfig.class)

public interface StationClient {

    @GetMapping("/api/stations/{id}")
    StationDto getStationById(@PathVariable("id") Long id);

}