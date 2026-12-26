package tn.esprit.previsionservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.previsionservice.dto.ReleveResponse;

import java.util.List;

@FeignClient(name = "releve-service", configuration = TokenFeignConfig.class)
public interface ReleveClient {

    @GetMapping("/releves/station/{stationId}")
    List<ReleveResponse> getRelevesParStation(@PathVariable("stationId") Long stationId);
}