package tn.esprit.gatewayservice.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

// Applique Random uniquement a station-service
@Configuration
@LoadBalancerClient(name = "station-service", configuration = StationLoadBalancerConfig.class)
public class StationLoadBalancerConfiguration {
}
