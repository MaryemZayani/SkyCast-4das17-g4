package tn.esprit.gatewayservice.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

// Applique PrevisionLoadBalancerConfig (Random) uniquement a prevision-service
@Configuration
@LoadBalancerClient(name = "prevision-service", configuration = PrevisionLoadBalancerConfig.class)
public class PrevisionLoadBalancerConfiguration {
}
