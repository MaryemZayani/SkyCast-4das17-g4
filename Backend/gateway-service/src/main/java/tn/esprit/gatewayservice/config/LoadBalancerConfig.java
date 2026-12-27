package tn.esprit.gatewayservice.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

// Applique VilleLoadBalancerConfig (Random) uniquement au service ville-service.
// Les autres services gardent l'algorithme par defaut (Round Robin).
@Configuration
@LoadBalancerClient(name = "ville-service", configuration = VilleLoadBalancerConfig.class)
public class LoadBalancerConfig {
}
