package tn.esprit.gatewayservice.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

@Configuration
@LoadBalancerClient(name = "alerte-service", configuration = AlerteLoadBalancerConfig.class)
public class LoadBalancerConfiguration {
}